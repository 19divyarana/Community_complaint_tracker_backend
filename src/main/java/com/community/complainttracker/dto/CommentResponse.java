package com.community.complainttracker.dto;

import java.time.LocalDateTime;

import com.community.complainttracker.model.Comment;

public record CommentResponse(Long id, String author, String message, LocalDateTime createdAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getAuthor(), c.getMessage(), c.getCreatedAt());
    }
}
