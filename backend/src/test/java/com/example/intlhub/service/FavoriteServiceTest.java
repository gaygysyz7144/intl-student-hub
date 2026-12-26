package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.FavoriteMapper;
import com.example.intlhub.mapper.PostMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// AI-assisted: unit tests for FavoriteService (only active posts, add and remove never fail, paging)
class FavoriteServiceTest {

    private FavoriteMapper favoriteMapper;
    private PostMapper postMapper;
    private FavoriteService service;

    @BeforeEach
    void setUp() {
        favoriteMapper = Mockito.mock(FavoriteMapper.class);
        postMapper = Mockito.mock(PostMapper.class);
        service = new FavoriteService(favoriteMapper, postMapper);
    }

    private Post post(String status) {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(1L);
        post.setStatus(status);
        return post;
    }

    @Test
    void addStoresTheFavoriteForAnActivePost() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post("ACTIVE"));

        service.add(2L, 10L);

        Mockito.verify(favoriteMapper).add(2L, 10L);
    }

    @Test
    void addOfMissingPostReturnsNotFound() {
        Mockito.when(postMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.add(2L, 99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        Mockito.verifyNoInteractions(favoriteMapper);
    }

    @Test
    void addOfClosedOrRemovedPostReturnsNotFound() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post("REMOVED"));

        ApiException ex = assertThrows(ApiException.class, () -> service.add(2L, 10L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        Mockito.verifyNoInteractions(favoriteMapper);
    }

    @Test
    void removeAlwaysCallsTheMapperWithoutChecks() {
        service.remove(2L, 10L);

        Mockito.verify(favoriteMapper).remove(2L, 10L);
        Mockito.verifyNoInteractions(postMapper);
    }

    @Test
    void listLimitsPageSizeAndComputesOffset() {
        Mockito.when(favoriteMapper.findByUser(2L, 50, 50)).thenReturn(List.of(post("ACTIVE")));
        Mockito.when(favoriteMapper.countByUser(2L)).thenReturn(51L);

        PageResponse<PostResponse> page = service.list(2L, 2, 500);

        assertEquals(50, page.size());
        assertEquals(51L, page.total());
        assertEquals(1, page.items().size());
    }

    @Test
    void listCorrectsPageNumberBelowOne() {
        Mockito.when(favoriteMapper.findByUser(2L, 10, 0)).thenReturn(List.of());

        PageResponse<PostResponse> page = service.list(2L, -5, 10);

        assertEquals(1, page.page());
    }
}
