package com.community.complainttracker.dto;

import com.community.complainttracker.model.Role;
import com.community.complainttracker.model.User;

public record AuthResponse(String token, String tokenType, String name, String email, Role role,
        Long communityId, String communityName) {

    public static AuthResponse of(String token, User user) {
        return new AuthResponse(token, "Bearer", user.getName(), user.getEmail(), user.getRole(),
                user.getCommunity().getId(), user.getCommunity().getName());
    }
}
