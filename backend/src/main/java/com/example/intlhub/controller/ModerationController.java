package com.example.intlhub.controller;

import com.example.intlhub.dto.PageResponse;
import com.example.intlhub.dto.ReportRequest;
import com.example.intlhub.dto.ReportResponse;
import com.example.intlhub.service.ModerationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// AI-assisted: all endpoints need a valid token. The /api/admin endpoints also check the ADMIN role in the service.
@RestController
@RequestMapping("/api")
public class ModerationController {

    private final ModerationService moderationService;

    public ModerationController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @PostMapping("/posts/{id}/report")
    public ResponseEntity<ReportResponse> report(@PathVariable Long id,
                                                 @Valid @RequestBody ReportRequest request,
                                                 @RequestAttribute("userId") Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moderationService.report(id, userId, request));
    }

    @GetMapping("/admin/reports")
    public PageResponse<ReportResponse> reports(@RequestParam(defaultValue = "OPEN") String status,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestAttribute("role") String role) {
        return moderationService.listReports(role, status, page, size);
    }

    @PostMapping("/admin/posts/{id}/remove")
    public ResponseEntity<Void> remove(@PathVariable Long id, @RequestAttribute("role") String role) {
        moderationService.removePost(id, role);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/reports/{id}/dismiss")
    public ResponseEntity<Void> dismiss(@PathVariable Long id, @RequestAttribute("role") String role) {
        moderationService.dismiss(id, role);
        return ResponseEntity.noContent().build();
    }
}
