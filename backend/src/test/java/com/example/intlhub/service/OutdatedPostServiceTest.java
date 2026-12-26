package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// AI-assisted: unit tests for OutdatedPostService (ownership, status rules, paging, configuration).
// The date rule itself is SQL in PostMapper and is checked by the curl tests (T-09).
class OutdatedPostServiceTest {

    private static final int DAYS = 30;

    private PostMapper postMapper;
    private OutdatedPostService service;

    @BeforeEach
    void setUp() {
        postMapper = Mockito.mock(PostMapper.class);
        service = new OutdatedPostService(postMapper, DAYS);
    }

    private Post post(Long ownerId, String status) {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(ownerId);
        post.setCategory("HOUSING");
        post.setTitle("Room for rent");
        post.setContent("Nice room");
        post.setStatus(status);
        return post;
    }

    @Test
    void listUsesConfiguredDaysAndCallerId() {
        Mockito.when(postMapper.findOutdatedByUser(1L, DAYS, 10, 0)).thenReturn(List.of(post(1L, "ACTIVE")));
        Mockito.when(postMapper.countOutdatedByUser(1L, DAYS)).thenReturn(1L);

        PageResponse<PostResponse> page = service.myOutdated(1L, 1, 10);

        assertEquals(1, page.items().size());
        assertEquals(1L, page.total());
    }

    @Test
    void listLimitsPageSizeAndComputesOffset() {
        Mockito.when(postMapper.findOutdatedByUser(1L, DAYS, 50, 100)).thenReturn(List.of());

        PageResponse<PostResponse> page = service.myOutdated(1L, 3, 1000);

        assertEquals(50, page.size());
        assertEquals(3, page.page());
        Mockito.verify(postMapper).findOutdatedByUser(1L, DAYS, 50, 100);
    }

    @Test
    void renewByOwnerTouchesThePost() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        service.renew(10L, 1L, "USER");

        Mockito.verify(postMapper).touch(10L);
    }

    @Test
    void renewAllowsAdmin() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        service.renew(10L, 2L, "ADMIN");

        Mockito.verify(postMapper).touch(10L);
    }

    @Test
    void renewRejectsNonOwner() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        ApiException ex = assertThrows(ApiException.class, () -> service.renew(10L, 2L, "USER"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verify(postMapper, Mockito.never()).touch(Mockito.anyLong());
    }

    @Test
    void renewMissingPostReturnsNotFound() {
        Mockito.when(postMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.renew(99L, 1L, "USER"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void renewClosedPostIsRejected() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "CLOSED"));

        ApiException ex = assertThrows(ApiException.class, () -> service.renew(10L, 1L, "USER"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        Mockito.verify(postMapper, Mockito.never()).touch(Mockito.anyLong());
    }

    @Test
    void closeByOwnerSetsStatusClosed() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        service.close(10L, 1L, "USER");

        Mockito.verify(postMapper).updateStatus(10L, "CLOSED");
    }

    @Test
    void closeRejectsNonOwner() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        ApiException ex = assertThrows(ApiException.class, () -> service.close(10L, 2L, "USER"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verify(postMapper, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyString());
    }

    @Test
    void closeIsIdempotent() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "CLOSED"));

        service.close(10L, 1L, "USER");

        Mockito.verify(postMapper, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyString());
    }

    @Test
    void closeKeepsAPostThatAnAdminRemoved() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "REMOVED"));

        service.close(10L, 1L, "USER");

        Mockito.verify(postMapper, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyString());
    }

    @Test
    void invalidConfigurationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new OutdatedPostService(postMapper, 0));
    }
}
