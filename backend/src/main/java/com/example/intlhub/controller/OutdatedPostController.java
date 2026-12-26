package com.example.intlhub.controller;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.PostResponse;
import com.example.intlhub.service.OutdatedPostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// AI-assisted: all three endpoints need a valid token. The list lives under /api/users/me (not /api/posts)
// because GET /api/posts/** is public and would not carry the user id.
@RestController
@RequestMapping("/api")
public class OutdatedPostController {

    private final OutdatedPostService outdatedPostService;

    public OutdatedPostController(OutdatedPostService outdatedPostService) {
        this.outdatedPostService = outdatedPostService;
    }

    @GetMapping("/users/me/outdated-posts")
    public PageResponse<PostResponse> myOutdated(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestAttribute("userId") Long userId) {
        return outdatedPostService.myOutdated(userId, page, size);
    }

    @PostMapping("/posts/{id}/renew")
    public PostResponse renew(@PathVariable Long id,
                              @RequestAttribute("userId") Long userId,
                              @RequestAttribute("role") String role) {
        return outdatedPostService.renew(id, userId, role);
    }

    @PostMapping("/posts/{id}/close")
    public ResponseEntity<Void> close(@PathVariable Long id,
                                      @RequestAttribute("userId") Long userId,
                                      @RequestAttribute("role") String role) {
        outdatedPostService.close(id, userId, role);
        return ResponseEntity.noContent().build();
    }
}
