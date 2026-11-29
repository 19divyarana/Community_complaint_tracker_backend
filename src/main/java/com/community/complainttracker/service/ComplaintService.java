package com.community.complainttracker.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.community.complainttracker.dto.CommentRequest;
import com.community.complainttracker.dto.ComplaintRequest;
import com.community.complainttracker.dto.ComplaintResponse;
import com.community.complainttracker.model.ComplaintStatus;

/** Every operation is scoped to the community of the logged-in user. */
public interface ComplaintService {

    ComplaintResponse createComplaint(ComplaintRequest request, MultipartFile image, String userEmail);

    /** Community feed: all complaints of the user's community. */
    List<ComplaintResponse> getCommunityComplaints(String userEmail);

    List<ComplaintResponse> getMyComplaints(String userEmail);

    ComplaintResponse getComplaintById(Long id, String userEmail);

    ComplaintResponse updateStatus(Long id, ComplaintStatus status, String userEmail);

    ComplaintResponse addComment(Long id, CommentRequest request, String userEmail);

    /** "Me too" toggle. */
    ComplaintResponse toggleUpvote(Long id, String userEmail);

    ComplaintResponse reanalyzeWithAI(Long id, String userEmail);

    void deleteComplaint(Long id, String userEmail);

    Map<String, Object> getStats(String userEmail);
}
