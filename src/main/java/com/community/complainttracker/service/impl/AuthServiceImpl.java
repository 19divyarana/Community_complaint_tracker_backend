package com.community.complainttracker.service.impl;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.community.complainttracker.dto.AuthResponse;
import com.community.complainttracker.dto.CommunityRegisterRequest;
import com.community.complainttracker.dto.CommunityResponse;
import com.community.complainttracker.dto.LoginRequest;
import com.community.complainttracker.dto.RegisterRequest;
import com.community.complainttracker.exception.ResourceNotFoundException;
import com.community.complainttracker.model.Community;
import com.community.complainttracker.model.Role;
import com.community.complainttracker.model.User;
import com.community.complainttracker.repository.CommunityRepository;
import com.community.complainttracker.repository.UserRepository;
import com.community.complainttracker.security.JwtUtil;
import com.community.complainttracker.service.AuthService;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserRepository userRepository, CommunityRepository communityRepository,
            PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        Community community = communityRepository.findById(request.communityId())
                .orElseThrow(() -> new ResourceNotFoundException("Community not found"));
        User user = createUser(request.name(), request.email(), request.password(), Role.RESIDENT, community);
        return respond(user);
    }

    @Override
    @CacheEvict(value = "communities", allEntries = true)
    public AuthResponse registerCommunity(CommunityRegisterRequest request) {
        String name = request.communityName().trim();
        if (communityRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("A community with this name already exists");
        }
        if (userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Community community = communityRepository.save(new Community(name));
        User admin = createUser(request.name(), request.email(), request.password(), Role.ADMIN, community);
        return respond(admin);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if (user.getCommunity() == null || !user.getCommunity().getId().equals(request.communityId())) {
            throw new BadCredentialsException("This account does not belong to the selected community");
        }
        return respond(user);
    }

    @Override
    @Cacheable("communities")
    @Transactional(readOnly = true)
    public List<CommunityResponse> getCommunities() {
        return communityRepository.findAllByOrderByNameAsc().stream().map(CommunityResponse::from).toList();
    }

    private User createUser(String name, String email, String rawPassword, Role role, Community community) {
        String normalized = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalized)) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalized);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setCommunity(community);
        return userRepository.save(user);
    }

    private AuthResponse respond(User user) {
        return AuthResponse.of(jwtUtil.generateToken(user.getEmail(), user.getRole().name()), user);
    }
}
