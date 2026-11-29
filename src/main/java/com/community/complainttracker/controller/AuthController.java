package com.community.complainttracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.community.complainttracker.dto.AuthResponse;
import com.community.complainttracker.dto.CommunityRegisterRequest;
import com.community.complainttracker.dto.CommunityResponse;
import com.community.complainttracker.dto.LoginRequest;
import com.community.complainttracker.dto.RegisterRequest;
import com.community.complainttracker.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Public list used by the login / register dropdown. */
    @GetMapping("/communities")
    public List<CommunityResponse> communities() {
        return authService.getCommunities();
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/register-community")
    public ResponseEntity<AuthResponse> registerCommunity(@Valid @RequestBody CommunityRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCommunity(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
