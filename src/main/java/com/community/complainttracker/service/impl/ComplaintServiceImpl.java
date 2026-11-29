package com.community.complainttracker.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.community.complainttracker.dto.CommentRequest;
import com.community.complainttracker.dto.ComplaintRequest;
import com.community.complainttracker.dto.ComplaintResponse;
import com.community.complainttracker.dto.GroqAnalysis;
import com.community.complainttracker.exception.ResourceNotFoundException;
import com.community.complainttracker.model.Comment;
import com.community.complainttracker.model.Complaint;
import com.community.complainttracker.model.ComplaintCategory;
import com.community.complainttracker.model.ComplaintStatus;
import com.community.complainttracker.model.Role;
import com.community.complainttracker.model.User;
import com.community.complainttracker.repository.ComplaintRepository;
import com.community.complainttracker.repository.UserRepository;
import com.community.complainttracker.service.ComplaintService;
import com.community.complainttracker.service.FileStorageService;
import com.community.complainttracker.service.GroqService;

@Service
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final GroqService groqService;
    private final FileStorageService fileStorageService;

    public ComplaintServiceImpl(ComplaintRepository complaintRepository, UserRepository userRepository,
            GroqService groqService, FileStorageService fileStorageService) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.groqService = groqService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public ComplaintResponse createComplaint(ComplaintRequest request, MultipartFile image, String userEmail) {
        User user = findUser(userEmail);
        requireCommunity(user);

        Complaint complaint = new Complaint();
        complaint.setTitle(request.title());
        complaint.setDescription(request.description());
        complaint.setLocation(request.location());
        complaint.setResidentName(user.getName());
        complaint.setResidentEmail(user.getEmail());
        complaint.setCommunity(user.getCommunity());
        complaint.setStatus(ComplaintStatus.OPEN);
        complaint.setImageUrl(fileStorageService.store(image));

        applyAnalysis(complaint);
        return toResponse(complaintRepository.save(complaint), user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getCommunityComplaints(String userEmail) {
        User user = findUser(userEmail);
        requireCommunity(user);
        return complaintRepository.findByCommunityIdOrderByCreatedAtDesc(user.getCommunity().getId())
                .stream().map(c -> toResponse(c, user)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(String userEmail) {
        User user = findUser(userEmail);
        return complaintRepository.findByResidentEmailOrderByCreatedAtDesc(user.getEmail())
                .stream().map(c -> toResponse(c, user)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id, String userEmail) {
        User user = findUser(userEmail);
        return toResponse(findInCommunity(id, user), user);
    }

    @Override
    public ComplaintResponse updateStatus(Long id, ComplaintStatus status, String userEmail) {
        User user = findUser(userEmail);
        Complaint complaint = findInCommunity(id, user);
        complaint.setStatus(status);
        return toResponse(complaintRepository.save(complaint), user);
    }

    @Override
    public ComplaintResponse addComment(Long id, CommentRequest request, String userEmail) {
        User user = findUser(userEmail);
        Complaint complaint = findInCommunity(id, user);

        Comment comment = new Comment();
        comment.setAuthor(user.getRole() == Role.ADMIN ? user.getName() + " (Admin)" : user.getName());
        comment.setMessage(request.message());
        complaint.addComment(comment);
        return toResponse(complaintRepository.saveAndFlush(complaint), user);
    }

    @Override
    public ComplaintResponse toggleUpvote(Long id, String userEmail) {
        User user = findUser(userEmail);
        Complaint complaint = findInCommunity(id, user);
        Set<Long> voters = complaint.getUpvotedBy();
        if (!voters.add(user.getId())) {
            voters.remove(user.getId());
        }
        return toResponse(complaintRepository.save(complaint), user);
    }

    @Override
    public ComplaintResponse reanalyzeWithAI(Long id, String userEmail) {
        User user = findUser(userEmail);
        Complaint complaint = findInCommunity(id, user);
        applyAnalysis(complaint);
        return toResponse(complaintRepository.save(complaint), user);
    }

    @Override
    public void deleteComplaint(Long id, String userEmail) {
        User user = findUser(userEmail);
        Complaint complaint = findInCommunity(id, user);
        String imageUrl = complaint.getImageUrl();
        complaintRepository.delete(complaint);
        fileStorageService.delete(imageUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStats(String userEmail) {
        User user = findUser(userEmail);
        requireCommunity(user);
        Long cid = user.getCommunity().getId();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ComplaintStatus s : ComplaintStatus.values()) {
            byStatus.put(s.name(), complaintRepository.countByCommunityIdAndStatus(cid, s));
        }
        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (ComplaintCategory c : ComplaintCategory.values()) {
            byCategory.put(c.name(), complaintRepository.countByCommunityIdAndCategory(cid, c));
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", complaintRepository.countByCommunityId(cid));
        stats.put("byStatus", byStatus);
        stats.put("byCategory", byCategory);
        return stats;
    }

    // ---------------- helpers ----------------

    private void applyAnalysis(Complaint complaint) {
        GroqAnalysis analysis = groqService.analyze(
                complaint.getTitle(), complaint.getDescription(), complaint.getLocation());
        complaint.setCategory(analysis.category());
        complaint.setPriority(analysis.priority());
        complaint.setAiSummary(analysis.summary());
    }

    private ComplaintResponse toResponse(Complaint complaint, User viewer) {
        return ComplaintResponse.from(complaint, viewer.getId());
    }

    private void requireCommunity(User user) {
        if (user.getCommunity() == null) {
            throw new IllegalStateException("Your account is not linked to a community");
        }
    }

    /** Complaint must exist AND belong to the same community as the user. */
    private Complaint findInCommunity(Long id, User user) {
        requireCommunity(user);
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        if (complaint.getCommunity() == null || !complaint.getCommunity().getId().equals(user.getCommunity().getId())) {
            throw new ResourceNotFoundException("Complaint not found with id: " + id);
        }
        return complaint;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
