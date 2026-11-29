package com.community.complainttracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(
        @NotNull(message = "Please select your community") Long communityId,
        @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Password is required") String password) {
}
