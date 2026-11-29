package com.community.complainttracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.community.complainttracker.model.ImageFile;

@Repository
public interface ImageFileRepository extends JpaRepository<ImageFile, String> {
}
