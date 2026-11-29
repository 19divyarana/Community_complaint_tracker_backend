package com.community.complainttracker.service.impl;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.community.complainttracker.dto.GroqAnalysis;
import com.community.complainttracker.model.ComplaintCategory;
import com.community.complainttracker.model.ComplaintPriority;
import com.community.complainttracker.service.GroqService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GroqServiceImpl implements GroqService {

    private static final Logger log = LoggerFactory.getLogger(GroqServiceImpl.class);

    private static final String SYSTEM_PROMPT = """
            You are an assistant for a community/apartment complaint tracking system.
            Analyze the complaint and reply ONLY with a JSON object with exactly these keys:
            "category": one of WATER, ELECTRICITY, ROAD, SANITATION, NOISE, SECURITY, PARKING, STREET_LIGHT, OTHER
            "priority": one of LOW, MEDIUM, HIGH, CRITICAL (CRITICAL = danger to life/safety)
            "summary": a one-sentence summary (max 25 words)
            """;

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${groq.api.key:}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.model}")
    private String model;

    public GroqServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public GroqAnalysis analyze(String title, String description, String location) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("GROQ_API_KEY not set - skipping AI analysis");
            return GroqAnalysis.fallback();
        }
        try {
            String userPrompt = "Title: " + title + "\nDescription: " + description
                    + "\nLocation: " + (location == null ? "N/A" : location);

            Map<String, Object> body = Map.of(
                    "model", model,
                    "temperature", 0.2,
                    "response_format", Map.of("type", "json_object"),
                    "messages", List.of(
                            Map.of("role", "system", "content", SYSTEM_PROMPT),
                            Map.of("role", "user", "content", userPrompt)));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    apiUrl, new HttpEntity<>(body, headers), String.class);

            JsonNode root = mapper.readTree(response.getBody());
            String content = root.path("choices").path(0).path("message").path("content").asText();
            JsonNode json = mapper.readTree(content);

            ComplaintCategory category = parseEnum(ComplaintCategory.class,
                    json.path("category").asText(), ComplaintCategory.OTHER);
            ComplaintPriority priority = parseEnum(ComplaintPriority.class,
                    json.path("priority").asText(), ComplaintPriority.MEDIUM);
            String summary = json.path("summary").asText(null);
            if (summary != null && summary.length() > 480) {
                summary = summary.substring(0, 480);
            }
            return new GroqAnalysis(category, priority, summary);
        } catch (Exception e) {
            log.error("Groq API call failed: {}", e.getMessage());
            return GroqAnalysis.fallback();
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value, E defaultValue) {
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
