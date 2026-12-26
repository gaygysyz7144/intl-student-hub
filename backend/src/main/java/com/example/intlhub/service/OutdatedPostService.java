package com.example.intlhub.service;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

// AI-assisted: outdated-post detection. A post is outdated when it is ACTIVE and has not been edited or renewed
// for app.posts.outdated-days days. The owner can renew it (still valid) or close it (no longer needed).
// Nothing is closed automatically: the owner decides.
@Service
public class OutdatedPostService {

    static final String STATUS_ACTIVE = "ACTIVE";
    static final String STATUS_CLOSED = "CLOSED";
    private static final int MAX_PAGE_SIZE = 50;

    private final PostMapper postMapper;
    private final int outdatedDays;

    public OutdatedPostService(PostMapper postMapper,
                               @Value("${app.posts.outdated-days:30}") int outdatedDays) {
        if (outdatedDays < 1) {
            throw new IllegalArgumentException("app.posts.outdated-days must be at least 1");
        }
        this.postMapper = postMapper;
        this.outdatedDays = outdatedDays;
    }

    /** The caller's own outdated posts, the ones that have waited longest first. */
    public PageResponse<PostResponse> myOutdated(Long userId, int page, int size) {
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * safeSize;

        List<PostResponse> items = postMapper.findOutdatedByUser(userId, outdatedDays, safeSize, offset)
                .stream().map(PostResponse::from).toList();
        long total = postMapper.countOutdatedByUser(userId, outdatedDays);
        return new PageResponse<>(items, safePage, safeSize, total);
    }

    /** "The post is still valid": sets updated_at to now, so the post is no longer outdated. */
    public PostResponse renew(Long id, Long userId, String role) {
        Post post = loadOwnedPost(id, userId, role);
        if (!STATUS_ACTIVE.equals(post.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Only active posts can be renewed");
        }
        postMapper.touch(id);
        return PostResponse.from(postMapper.findById(id));
    }

    /** "I do not need this any more": closed posts leave the public list and the recommendations. Idempotent. */
    public void close(Long id, Long userId, String role) {
        Post post = loadOwnedPost(id, userId, role);
        // Only an active post can be closed. A closed post stays closed, and a post that an admin removed stays removed.
        if (!STATUS_ACTIVE.equals(post.getStatus())) {
            return;
        }
        postMapper.updateStatus(id, STATUS_CLOSED);
    }

    /** Loads a post and checks that the caller is the author or an admin. */
    private Post loadOwnedPost(Long id, Long userId, String role) {
        Post post = postMapper.findById(id);
        if (post == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Post not found");
        }
        boolean isOwner = post.getUserId().equals(userId);
        boolean isAdmin = "ADMIN".equals(role);
        if (!isOwner && !isAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own posts");
        }
        return post;
    }
}
