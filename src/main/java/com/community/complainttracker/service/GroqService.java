package com.community.complainttracker.service;

import com.community.complainttracker.dto.GroqAnalysis;

public interface GroqService {

    /** Uses the Groq API to classify a complaint (category, priority) and summarize it. */
    GroqAnalysis analyze(String title, String description, String location);
}
