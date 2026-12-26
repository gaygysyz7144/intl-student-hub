package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.ReportRequest;
import com.example.intlhub.dto.ReportResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.entity.PostReport;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import com.example.intlhub.mapper.PostReportMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

// AI-assisted: moderation. Users report posts; only an admin can see the reports and remove a post or dismiss a report.
// "Remove" sets the status REMOVED instead of deleting the row, so the post stays as evidence and nothing is lost.
@Service
public class ModerationService {

    static final String POST_ACTIVE = "ACTIVE";
    static final String POST_REMOVED = "REMOVED";
    static final String REPORT_OPEN = "OPEN";
    static final String REPORT_ACTIONED = "ACTIONED";
    static final String REPORT_DISMISSED = "DISMISSED";
    private static final Set<String> REPORT_STATUSES = Set.of(REPORT_OPEN, REPORT_ACTIONED, REPORT_DISMISSED);
    private static final int MAX_PAGE_SIZE = 50;

    private final PostMapper postMapper;
    private final PostReportMapper reportMapper;

    public ModerationService(PostMapper postMapper, PostReportMapper reportMapper) {
        this.postMapper = postMapper;
        this.reportMapper = reportMapper;
    }

    /** Any logged-in user may report an active post of someone else, once. */
    public ReportResponse report(Long postId, Long reporterId, ReportRequest request) {
        Post post = postMapper.findById(postId);
        if (post == null || !POST_ACTIVE.equals(post.getStatus())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Post not found");
        }
        if (post.getUserId().equals(reporterId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot report your own post");
        }
        if (reportMapper.countByPostAndReporter(postId, reporterId) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "You already reported this post");
        }
        PostReport report = new PostReport();
        report.setPostId(postId);
        report.setReporterId(reporterId);
        report.setReason(request.reason().trim());
        reportMapper.insert(report);
        return ReportResponse.from(reportMapper.findById(report.getId()));
    }

    /** Admin only: reports with the given status (OPEN by default), oldest first. */
    public PageResponse<ReportResponse> listReports(String role, String status, int page, int size) {
        requireAdmin(role);
        String wanted = status == null || status.isBlank() ? REPORT_OPEN : status.toUpperCase(java.util.Locale.ROOT);
        if (!REPORT_STATUSES.contains(wanted)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be OPEN, ACTIONED or DISMISSED");
        }
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * safeSize;

        List<ReportResponse> items = reportMapper.findByStatus(wanted, safeSize, offset)
                .stream().map(ReportResponse::from).toList();
        return new PageResponse<>(items, safePage, safeSize, reportMapper.countByStatus(wanted));
    }

    /** Admin only: hides the post everywhere and closes all open reports about it. Repeating it is fine. */
    public void removePost(Long postId, String role) {
        requireAdmin(role);
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Post not found");
        }
        if (!POST_REMOVED.equals(post.getStatus())) {
            postMapper.updateStatus(postId, POST_REMOVED);
        }
        reportMapper.resolveOpenForPost(postId);
    }

    /** Admin only: the report was wrong, the post stays. A report that was already handled cannot be changed. */
    public void dismiss(Long reportId, String role) {
        requireAdmin(role);
        PostReport report = reportMapper.findById(reportId);
        if (report == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Report not found");
        }
        if (!REPORT_OPEN.equals(report.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "This report was already handled");
        }
        reportMapper.resolve(reportId, REPORT_DISMISSED);
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin only");
        }
    }
}
