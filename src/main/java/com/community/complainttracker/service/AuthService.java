package com.community.complainttracker.service;

import java.util.List;

import com.community.complainttracker.dto.AuthResponse;
import com.community.complainttracker.dto.CommunityRegisterRequest;
import com.community.complainttracker.dto.CommunityResponse;
import com.community.complainttracker.dto.LoginRequest;
import com.community.complainttracker.dto.RegisterRequest;

public interface AuthService {

    /** Join an existing community as a RESIDENT. */
    AuthResponse register(RegisterRequest request);

    /** Create a new community; the creator becomes its ADMIN. */
    AuthResponse registerCommunity(CommunityRegisterRequest request);

    AuthResponse login(LoginRequest request);

    List<CommunityResponse> getCommunities();
}
