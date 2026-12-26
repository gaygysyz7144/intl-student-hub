package com.example.intlhub.controller;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// AI-assisted: the author's own posts with every status. It lives under /api/users/me, not /api/posts,
// because GET /api/posts/** is public and would not carry the user id.
@RestController
@RequestMapping("/api/users/me")
public class MyPostsController {

    private final PostService postService;

    public MyPostsController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/posts")
    public PageResponse<PostResponse> myPosts(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestAttribute("userId") Long userId) {
        return postService.mine(userId, page, size);
    }
}
