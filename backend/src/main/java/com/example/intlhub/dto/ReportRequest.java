package com.example.intlhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// AI-assisted: input for POST /api/posts/{id}/report. The reporter comes from the token, not from the input.
public record ReportRequest(
        @NotBlank @Size(min = 3, max = 255)
        String reason
) {}
