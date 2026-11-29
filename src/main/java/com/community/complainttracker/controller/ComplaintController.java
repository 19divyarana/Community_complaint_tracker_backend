package com.community.complainttracker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.community.complainttracker.dto.CommentRequest;
import com.community.complainttracker.dto.ComplaintRequest;
import com.community.complainttracker.dto.ComplaintResponse;
import com.community.complainttracker.dto.StatusUpdateRequest;
import com.community.complainttracker.service.ComplaintService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    /** Submit a complaint (multipart: title, description, location, optional image). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComplaintResponse> create(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) String location,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Authentication auth) {
        if (title.isBlank() || description.isBlank()) {
            throw new IllegalArgumentException("Title and description are required");
        }
        if (title.length() > 150 || description.length() > 2000 || (location != null && location.length() > 200)) {
            throw new IllegalArgumentException("Title (150), description (2000) or location (200) is too long");
        }
        ComplaintRequest request = new ComplaintRequest(title.trim(), description.trim(),
                location == null ? null : location.trim());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.createComplaint(request, image, auth.getName()));
    }

    /** Community feed - everyone in the same community can see it. */
    @GetMapping
    public List<ComplaintResponse> feed(Authentication auth) {
        return complaintService.getCommunityComplaints(auth.getName());
    }

    @GetMapping("/my")
    public List<ComplaintResponse> myComplaints(Authentication auth) {
        return complaintService.getMyComplaints(auth.getName());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> stats(Authentication auth) {
        return complaintService.getStats(auth.getName());
    }

    @GetMapping("/{id}")
    public ComplaintResponse getById(@PathVariable Long id, Authentication auth) {
        return complaintService.getComplaintById(id, auth.getName());
    }

    /** Any community member can comment / give an opinion. */
    @PostMapping("/{id}/comments")
    public ResponseEntity<ComplaintResponse> addComment(@PathVariable Long id,
            @Valid @RequestBody CommentRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.addComment(id, request, auth.getName()));
    }

    /** "Me too" toggle. */
    @PostMapping("/{id}/upvote")
    public ComplaintResponse upvote(@PathVariable Long id, Authentication auth) {
        return complaintService.toggleUpvote(id, auth.getName());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ComplaintResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
            Authentication auth) {
        return complaintService.updateStatus(id, request.status(), auth.getName());
    }

    @PostMapping("/{id}/reanalyze")
    @PreAuthorize("hasRole('ADMIN')")
    public ComplaintResponse reanalyze(@PathVariable Long id, Authentication auth) {
        return complaintService.reanalyzeWithAI(id, auth.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        complaintService.deleteComplaint(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
