package com.community.complainttracker.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /** Saves an image and returns its public URL path (e.g. /uploads/abc.jpg), or null if no file. */
    String store(MultipartFile file);

    void delete(String urlPath);
}
