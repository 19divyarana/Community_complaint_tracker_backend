package com.community.complainttracker.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.community.complainttracker.model.Complaint;
import com.community.complainttracker.model.ComplaintCategory;
import com.community.complainttracker.model.ComplaintPriority;
import com.community.complainttracker.model.ComplaintStatus;

public record ComplaintResponse(
        Long id,
        String title,
        String description,
        String location,
        String imageUrl,
        String residentName,
        String residentEmail,
        ComplaintCategory category,
        ComplaintPriority priority,
        ComplaintStatus status,
        String aiSummary,
        int upvotes,
        boolean upvotedByMe,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<CommentResponse> comments) {

    public static ComplaintResponse from(Complaint c, Long viewerId) {
        return new ComplaintResponse(
                c.getId(), c.getTitle(), c.getDescription(), c.getLocation(), c.getImageUrl(),
                c.getResidentName(), c.getResidentEmail(),
                c.getCategory(), c.getPriority(), c.getStatus(), c.getAiSummary(),
                c.getUpvotedBy().size(), c.getUpvotedBy().contains(viewerId),
                c.getCreatedAt(), c.getUpdatedAt(),
                c.getComments().stream().map(CommentResponse::from).toList());
    }
}
