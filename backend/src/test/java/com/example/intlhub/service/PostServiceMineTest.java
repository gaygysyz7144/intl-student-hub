package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.mapper.PostMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// AI-assisted: unit test for PostService.mine (the author sees posts of every status)
class PostServiceMineTest {

    @Test
    void mineReturnsPostsOfEveryStatusWithPaging() {
        PostMapper postMapper = Mockito.mock(PostMapper.class);
        PostService service = new PostService(postMapper);
        Post active = new Post();
        active.setId(1L);
        active.setUserId(5L);
        active.setStatus("ACTIVE");
        Post removed = new Post();
        removed.setId(2L);
        removed.setUserId(5L);
        removed.setStatus("REMOVED");
        Mockito.when(postMapper.findByUser(5L, 50, 0)).thenReturn(List.of(active, removed));
        Mockito.when(postMapper.countByUser(5L)).thenReturn(2L);

        PageResponse<PostResponse> page = service.mine(5L, 1, 1000);

        assertEquals(2, page.items().size());
        assertEquals("REMOVED", page.items().get(1).status());
        assertEquals(2L, page.total());
        assertEquals(50, page.size());
    }
}
