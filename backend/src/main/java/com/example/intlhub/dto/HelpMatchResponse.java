package com.example.intlhub.dto;

import java.util.List;

// AI-assisted: result of matching one help request. detectedTags shows why the seniors were chosen.
public record HelpMatchResponse(
        List<String> detectedTags,
        List<SeniorMatchResponse> matches,
        String message
) {}
