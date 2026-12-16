
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.Complaint;
import com.homebite.backend.entity.Complaint.ComplaintStatus;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByUserId(Long userId);

    List<Complaint> findByOrderId(Long orderId);

    List<Complaint> findByComplaintStatus(ComplaintStatus complaintStatus);

    List<Complaint> findByUserIdAndComplaintStatus(
            Long userId, ComplaintStatus complaintStatus);
}
