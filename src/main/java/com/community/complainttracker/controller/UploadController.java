package com.community.complainttracker.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.community.complainttracker.repository.ImageFileRepository;

/** Public image endpoint: GET /uploads/{uuid}.jpg  (UUIDs are unguessable, files never change -> cache for 30 days). */
@RestController
public class UploadController {

    private final ImageFileRepository imageFileRepository;

    public UploadController(ImageFileRepository imageFileRepository) {
        this.imageFileRepository = imageFileRepository;
    }

    @GetMapping("/uploads/{name}")
    public ResponseEntity<byte[]> get(@PathVariable String name) {
        String id = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        return imageFileRepository.findById(id)
                .map(img -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(img.getContentType()))
                        .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic().immutable())
                        .body(img.getData()))
                .orElse(ResponseEntity.notFound().build());
    }
}
