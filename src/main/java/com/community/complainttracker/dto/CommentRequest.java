package com.community.complainttracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Message is required") @Size(max = 1000) String message) {
}
