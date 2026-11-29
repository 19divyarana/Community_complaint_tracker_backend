package com.community.complainttracker.dto;

import com.community.complainttracker.model.ComplaintCategory;
import com.community.complainttracker.model.ComplaintPriority;

/** Result of the Groq AI analysis of a complaint. */
public record GroqAnalysis(ComplaintCategory category, ComplaintPriority priority, String summary) {

    public static GroqAnalysis fallback() {
        return new GroqAnalysis(ComplaintCategory.OTHER, ComplaintPriority.MEDIUM, null);
    }
}
