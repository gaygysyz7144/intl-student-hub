package com.example.intlhub.service;

import com.example.intlhub.dto.TagResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.entity.Tag;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import com.example.intlhub.mapper.TagMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// AI-assisted: unit tests for TagService (unknown ids keep the old tags, duplicates count once, owner or admin only)
class TagServiceTest {

    private TagMapper tagMapper;
    private PostMapper postMapper;
    private TagService service;

    @BeforeEach
    void setUp() {
        tagMapper = Mockito.mock(TagMapper.class);
        postMapper = Mockito.mock(PostMapper.class);
        service = new TagService(tagMapper, postMapper);
    }

    private Tag tag(Long id, String name) {
        Tag tag = new Tag();
        tag.setId(id);
        tag.setName(name);
        return tag;
    }

    private Post post(Long ownerId, String status) {
        Post post = new Post();
        post.setId(10L);
        post.setUserId(ownerId);
        post.setStatus(status);
        return post;
    }

    @Test
    void allReturnsEveryTag() {
        Mockito.when(tagMapper.findAll()).thenReturn(List.of(tag(1L, "renting"), tag(2L, "travel")));

        List<TagResponse> tags = service.all();

        assertEquals(2, tags.size());
    }

    @Test
    void setUserTagsReplacesTheWholeSet() {
        Mockito.when(tagMapper.countByIds(List.of(1L, 2L))).thenReturn(2L);
        Mockito.when(tagMapper.findByUser(5L)).thenReturn(List.of(tag(1L, "renting"), tag(2L, "travel")));

        List<TagResponse> result = service.setUserTags(5L, List.of(1L, 2L));

        Mockito.verify(tagMapper).clearUserTags(5L);
        Mockito.verify(tagMapper).addUserTag(5L, 1L);
        Mockito.verify(tagMapper).addUserTag(5L, 2L);
        assertEquals(2, result.size());
    }

    @Test
    void setUserTagsWithAnUnknownIdKeepsTheOldTags() {
        Mockito.when(tagMapper.countByIds(List.of(1L, 99L))).thenReturn(1L);

        ApiException ex = assertThrows(ApiException.class, () -> service.setUserTags(5L, List.of(1L, 99L)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        Mockito.verify(tagMapper, Mockito.never()).clearUserTags(Mockito.anyLong());
    }

    @Test
    void sameIdTwiceCountsOnce() {
        Mockito.when(tagMapper.countByIds(List.of(1L))).thenReturn(1L);

        service.setUserTags(5L, List.of(1L, 1L));

        Mockito.verify(tagMapper, Mockito.times(1)).addUserTag(5L, 1L);
    }

    @Test
    void emptyListClearsAllUserTags() {
        service.setUserTags(5L, List.of());

        Mockito.verify(tagMapper).clearUserTags(5L);
        Mockito.verify(tagMapper, Mockito.never()).addUserTag(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    void postTagsOfAnInactivePostReturnNotFound() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "CLOSED"));

        ApiException ex = assertThrows(ApiException.class, () -> service.postTags(10L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void ownerMaySetPostTags() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));
        Mockito.when(tagMapper.countByIds(List.of(1L))).thenReturn(1L);
        Mockito.when(tagMapper.findByPost(10L)).thenReturn(List.of(tag(1L, "renting")));

        List<TagResponse> result = service.setPostTags(10L, 1L, "USER", List.of(1L));

        Mockito.verify(tagMapper).clearPostTags(10L);
        Mockito.verify(tagMapper).addPostTag(10L, 1L);
        assertEquals(1, result.size());
    }

    @Test
    void adminMaySetTagsOfSomeoneElsesPost() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        service.setPostTags(10L, 2L, "ADMIN", List.of());

        Mockito.verify(tagMapper).clearPostTags(10L);
    }

    @Test
    void otherUserMayNotSetPostTags() {
        Mockito.when(postMapper.findById(10L)).thenReturn(post(1L, "ACTIVE"));

        ApiException ex = assertThrows(ApiException.class, () -> service.setPostTags(10L, 2L, "USER", List.of(1L)));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verify(tagMapper, Mockito.never()).clearPostTags(Mockito.anyLong());
    }

    @Test
    void setPostTagsOfMissingPostReturnsNotFound() {
        Mockito.when(postMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.setPostTags(99L, 1L, "USER", List.of()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
