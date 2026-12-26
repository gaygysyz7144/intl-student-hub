package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.ReportRequest;
import com.example.intlhub.dto.ReportResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.entity.PostReport;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import com.example.intlhub.mapper.PostReportMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// AI-assisted: unit tests for ModerationService (who may do what, status rules, repeated actions).
// The SQL itself is checked by the curl tests T-12 to T-15.
class ModerationServiceTest {

    private PostMapper postMapper;
    private PostReportMapper reportMapper;
    private ModerationService service;

    @BeforeEach
    void setUp() {
        postMapper = Mockito.mock(PostMapper.class);
        reportMapper = Mockito.mock(PostReportMapper.class);
        service = new ModerationService(postMapper, reportMapper);
    }

    private Post post(Long ownerId, String status) {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(ownerId);
        post.setTitle("Some post");
        post.setStatus(status);
        return post;
    }

    private PostReport report(Long id, String status) {
        PostReport r = new PostReport();
        r.setId(id);
        r.setPostId(10L);
        r.setReporterId(2L);
        r.setReason("Spam");
        r.setStatus(status);
        return r;
    }

    private void insertSetsId(Long id) {
        Mockito.doAnswer(invocation -> {
            ((PostReport) invocation.getArgument(0)).setId(id);
            return 1;
        }).when(reportMapper).insert(Mockito.any(PostReport.class));
    }

    // ---- reporting ----

    @Test
    void reportStoresTrimmedReasonAndReporterFromToken() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));
        Mockito.when(reportMapper.countByPostAndReporter(10L, 2L)).thenReturn(0L);
        insertSetsId(5L);
        Mockito.when(reportMapper.findById(5L)).thenReturn(report(5L, "OPEN"));

        ReportResponse response = service.report(10L, 2L, new ReportRequest("  Spam  "));

        ArgumentCaptor<PostReport> captor = ArgumentCaptor.forClass(PostReport.class);
        Mockito.verify(reportMapper).insert(captor.capture());
        assertEquals("Spam", captor.getValue().getReason());
        assertEquals(2L, captor.getValue().getReporterId());
        assertEquals(10L, captor.getValue().getPostId());
        assertEquals(5L, response.id());
    }

    @Test
    void reportMissingPostReturnsNotFound() {
        Mockito.when(postMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.report(99L, 2L, new ReportRequest("Spam")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void reportOfInactivePostReturnsNotFound() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "REMOVED"));

        ApiException ex = assertThrows(ApiException.class, () -> service.report(10L, 2L, new ReportRequest("Spam")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void reportOfOwnPostIsRejected() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(2L, "ACTIVE"));

        ApiException ex = assertThrows(ApiException.class, () -> service.report(10L, 2L, new ReportRequest("Spam")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        Mockito.verify(reportMapper, Mockito.never()).insert(Mockito.any());
    }

    @Test
    void secondReportBySameUserIsRejected() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));
        Mockito.when(reportMapper.countByPostAndReporter(10L, 2L)).thenReturn(1L);

        ApiException ex = assertThrows(ApiException.class, () -> service.report(10L, 2L, new ReportRequest("Spam")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        Mockito.verify(reportMapper, Mockito.never()).insert(Mockito.any());
    }

    // ---- listing ----

    @Test
    void listIsAdminOnly() {
        ApiException ex = assertThrows(ApiException.class, () -> service.listReports("USER", "OPEN", 1, 10));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verifyNoInteractions(reportMapper);
    }

    @Test
    void listDefaultsToOpenReports() {
        Mockito.when(reportMapper.findByStatus("OPEN", 10, 0)).thenReturn(List.of(report(5L, "OPEN")));
        Mockito.when(reportMapper.countByStatus("OPEN")).thenReturn(1L);

        PageResponse<ReportResponse> page = service.listReports("ADMIN", null, 1, 10);

        assertEquals(1, page.items().size());
        assertEquals(1L, page.total());
    }

    @Test
    void listRejectsUnknownStatus() {
        ApiException ex = assertThrows(ApiException.class, () -> service.listReports("ADMIN", "WHATEVER", 1, 10));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void listLimitsPageSizeAndComputesOffset() {
        Mockito.when(reportMapper.findByStatus("DISMISSED", 50, 100)).thenReturn(List.of());

        PageResponse<ReportResponse> page = service.listReports("ADMIN", "dismissed", 3, 1000);

        assertEquals(50, page.size());
        Mockito.verify(reportMapper).findByStatus("DISMISSED", 50, 100);
    }

    // ---- removing a post ----

    @Test
    void removeSetsStatusRemovedAndClosesOpenReports() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        service.removePost(10L, "ADMIN");

        Mockito.verify(postMapper).updateStatus(10L, "REMOVED");
        Mockito.verify(reportMapper).resolveOpenForPost(10L);
    }

    @Test
    void removeIsAdminOnly() {
        ApiException ex = assertThrows(ApiException.class, () -> service.removePost(10L, "USER"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verifyNoInteractions(postMapper);
    }

    @Test
    void removeMissingPostReturnsNotFound() {
        Mockito.when(postMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.removePost(99L, "ADMIN"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void removeOfAlreadyRemovedPostOnlyClosesReports() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "REMOVED"));

        service.removePost(10L, "ADMIN");

        Mockito.verify(postMapper, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyString());
        Mockito.verify(reportMapper).resolveOpenForPost(10L);
    }

    // ---- dismissing a report ----

    @Test
    void dismissResolvesOpenReport() {
        Mockito.when(reportMapper.findById(5L)).thenReturn(report(5L, "OPEN"));

        service.dismiss(5L, "ADMIN");

        Mockito.verify(reportMapper).resolve(5L, "DISMISSED");
    }

    @Test
    void dismissIsAdminOnly() {
        ApiException ex = assertThrows(ApiException.class, () -> service.dismiss(5L, "USER"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verifyNoInteractions(reportMapper);
    }

    @Test
    void dismissMissingReportReturnsNotFound() {
        Mockito.when(reportMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.dismiss(99L, "ADMIN"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void dismissOfHandledReportIsRejected() {
        Mockito.when(reportMapper.findById(5L)).thenReturn(report(5L, "ACTIONED"));

        ApiException ex = assertThrows(ApiException.class, () -> service.dismiss(5L, "ADMIN"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        Mockito.verify(reportMapper, Mockito.never()).resolve(Mockito.anyLong(), Mockito.anyString());
    }
}
