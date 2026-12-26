package com.example.intlhub.controller;

import com.example.intlhub.dto.HelpMatchResponse;
import com.example.intlhub.service.HelpMatchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// AI-assisted: needs a valid token (the path is not under /api/posts, so it is not a public read)
@RestController
@RequestMapping("/api/help-requests")
public class HelpMatchController {

    private final HelpMatchService helpMatchService;

    public HelpMatchController(HelpMatchService helpMatchService) {
        this.helpMatchService = helpMatchService;
    }

    @GetMapping("/{postId}/matches")
    public HelpMatchResponse matches(@PathVariable Long postId,
                                     @RequestAttribute("userId") Long userId,
                                     @RequestAttribute("role") String role) {
        return helpMatchService.match(postId, userId, role);
    }
}
