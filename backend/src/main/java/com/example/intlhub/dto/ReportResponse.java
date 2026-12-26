package com.example.intlhub.dto;

import com.example.intlhub.entity.PostReport;

import java.time.LocalDateTime;

// AI-assisted: what the API returns about a report (names instead of whole users)
public record ReportResponse(
        Long id,
        Long postId,
        String postTitle,
        String postStatus,
        String postAuthorName,
        String reporterName,
        String reason,
        String status,
        LocalDateTime createdAt
) {
    public static ReportResponse from(PostReport r) {
        return new ReportResponse(r.getId(), r.getPostId(), r.getPostTitle(), r.getPostStatus(),
                r.getPostAuthorName(), r.getReporterName(), r.getReason(), r.getStatus(), r.getCreatedAt());
    }
}
