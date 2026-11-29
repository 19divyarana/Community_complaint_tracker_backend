package com.community.complainttracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintRequest(
        @NotBlank(message = "Title is required") @Size(max = 150) String title,
        @NotBlank(message = "Description is required") @Size(max = 2000) String description,
        @Size(max = 200) String location) {
}
