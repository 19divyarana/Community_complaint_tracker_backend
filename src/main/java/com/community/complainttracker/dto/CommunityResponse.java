package com.community.complainttracker.dto;

import com.community.complainttracker.model.Community;

public record CommunityResponse(Long id, String name) {

    public static CommunityResponse from(Community c) {
        return new CommunityResponse(c.getId(), c.getName());
    }
}
