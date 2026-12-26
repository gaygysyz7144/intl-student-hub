package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.mapper.RecommendationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// AI-assisted: unit tests for RecommendationService (paging rules; the matching itself is SQL, see the curl tests)
class RecommendationServiceTest {

    private RecommendationMapper mapper;
    private RecommendationService service;

    @BeforeEach
    void setUp() {
        mapper = Mockito.mock(RecommendationMapper.class);
        service = new RecommendationService(mapper);
    }

    @Test
    void passesUserIdAndPagingToTheMapper() {
        Post post = new Post();
        post.setId(3L);
        post.setUserId(9L);
        Mockito.when(mapper.recommend(1L, 10, 10)).thenReturn(List.of(post));
        Mockito.when(mapper.count(1L)).thenReturn(11L);

        PageResponse<PostResponse> page = service.recommend(1L, 2, 10);

        assertEquals(1, page.items().size());
        assertEquals(11L, page.total());
        assertEquals(2, page.page());
    }

    @Test
    void limitsPageSizeToFifty() {
        Mockito.when(mapper.recommend(1L, 50, 0)).thenReturn(List.of());

        PageResponse<PostResponse> page = service.recommend(1L, 1, 1000);

        assertEquals(50, page.size());
        assertTrue(page.items().isEmpty());
    }

    @Test
    void correctsPageAndSizeBelowOne() {
        Mockito.when(mapper.recommend(1L, 1, 0)).thenReturn(List.of());

        PageResponse<PostResponse> page = service.recommend(1L, 0, 0);

        assertEquals(1, page.page());
        assertEquals(1, page.size());
    }
}
