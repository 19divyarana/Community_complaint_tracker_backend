package com.community.complainttracker.dto;

import com.community.complainttracker.model.ComplaintStatus;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Status is required") ComplaintStatus status) {
}
