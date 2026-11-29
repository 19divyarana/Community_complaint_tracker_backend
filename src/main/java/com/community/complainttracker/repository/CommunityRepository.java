package com.community.complainttracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.community.complainttracker.model.Community;

@Repository
public interface CommunityRepository extends JpaRepository<Community, Long> {

    Optional<Community> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Community> findAllByOrderByNameAsc();
}
