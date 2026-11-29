package com.community.complainttracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.community.complainttracker.model.Complaint;
import com.community.complainttracker.model.ComplaintCategory;
import com.community.complainttracker.model.ComplaintStatus;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByCommunityIdOrderByCreatedAtDesc(Long communityId);

    List<Complaint> findByResidentEmailOrderByCreatedAtDesc(String residentEmail);

    List<Complaint> findByCommunityIsNull();

    long countByCommunityId(Long communityId);

    long countByCommunityIdAndStatus(Long communityId, ComplaintStatus status);

    long countByCommunityIdAndCategory(Long communityId, ComplaintCategory category);
}
