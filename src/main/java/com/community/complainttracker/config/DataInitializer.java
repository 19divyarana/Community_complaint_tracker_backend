package com.community.complainttracker.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.community.complainttracker.model.Community;
import com.community.complainttracker.model.Complaint;
import com.community.complainttracker.model.Role;
import com.community.complainttracker.model.User;
import com.community.complainttracker.repository.CommunityRepository;
import com.community.complainttracker.repository.ComplaintRepository;
import com.community.complainttracker.repository.UserRepository;

/** Creates the default community + admin, and links any old data to the default community. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final ComplaintRepository complaintRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.default-community}")
    private String defaultCommunityName;

    public DataInitializer(UserRepository userRepository, CommunityRepository communityRepository,
            ComplaintRepository complaintRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.complaintRepository = complaintRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Community defaultCommunity = communityRepository.findByNameIgnoreCase(defaultCommunityName)
                .orElseGet(() -> communityRepository.save(new Community(defaultCommunityName)));

        List<User> orphanUsers = userRepository.findByCommunityIsNull();
        orphanUsers.forEach(u -> u.setCommunity(defaultCommunity));
        userRepository.saveAll(orphanUsers);

        List<Complaint> orphanComplaints = complaintRepository.findByCommunityIsNull();
        orphanComplaints.forEach(c -> c.setCommunity(defaultCommunity));
        complaintRepository.saveAll(orphanComplaints);

        String email = adminEmail.toLowerCase();
        if (!userRepository.existsByEmail(email)) {
            User admin = new User();
            admin.setName(adminName);
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setCommunity(defaultCommunity);
            userRepository.save(admin);
            log.info("Default admin created: {}", email);
        }
    }
}
