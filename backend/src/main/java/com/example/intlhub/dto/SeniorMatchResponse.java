package com.example.intlhub.dto;

import com.example.intlhub.entity.SeniorCandidate;

import java.util.Arrays;
import java.util.List;

// AI-assisted: what the API shows about a matched senior student (public profile fields only)
public record SeniorMatchResponse(
        Long userId,
        String username,
        String nationality,
        String city,
        List<String> matchedTags
) {
    public static SeniorMatchResponse from(SeniorCandidate c) {
        List<String> tags = c.getMatchedTags() == null || c.getMatchedTags().isBlank()
                ? List.of()
                : Arrays.asList(c.getMatchedTags().split(","));
        return new SeniorMatchResponse(c.getId(), c.getUsername(), c.getNationality(), c.getCity(), tags);
    }
}
