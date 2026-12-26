package com.example.intlhub.dto;

import jakarta.validation.constraints.NotNull;

// AI-assisted: input for PUT /api/admin/users/{id}/senior
public record SeniorRequest(@NotNull Boolean isSenior) {}
