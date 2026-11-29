package com.community.complainttracker.service.impl;

import java.io.IOException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.community.complainttracker.model.ImageFile;
import com.community.complainttracker.repository.ImageFileRepository;
import com.community.complainttracker.service.FileStorageService;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final ImageFileRepository imageFileRepository;

    public FileStorageServiceImpl(ImageFileRepository imageFileRepository) {
        this.imageFileRepository = imageFileRepository;
    }

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String type = file.getContentType() == null ? "" : file.getContentType();
        String ext;
        switch (type) {
            case "image/jpeg": ext = ".jpg"; break;
            case "image/png": ext = ".png"; break;
            case "image/webp": ext = ".webp"; break;
            case "image/gif": ext = ".gif"; break;
            default: throw new IllegalArgumentException("Only JPG, PNG, WEBP or GIF images are allowed");
        }
        ImageFile image = new ImageFile();
        image.setId(UUID.randomUUID().toString());
        image.setContentType(type);
        try {
            image.setData(file.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Could not read image", e);
        }
        imageFileRepository.save(image);
        return "/uploads/" + image.getId() + ext;
    }

    @Override
    public void delete(String urlPath) {
        if (urlPath == null || urlPath.isBlank()) {
            return;
        }
        String name = urlPath.substring(urlPath.lastIndexOf('/') + 1);
        String id = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        imageFileRepository.deleteById(id);
    }
}
