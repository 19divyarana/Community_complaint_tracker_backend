package com.community.complainttracker.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Enables Spring's in-memory cache (used for the public communities list). */
@Configuration
@EnableCaching
public class CacheConfig {
}
