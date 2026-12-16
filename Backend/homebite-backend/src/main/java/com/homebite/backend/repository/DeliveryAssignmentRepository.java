
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DeliveryAssignment;
import com.homebite.backend.entity.DeliveryAssignment.AssignmentStatus;

@Repository
public interface DeliveryAssignmentRepository
        extends JpaRepository<DeliveryAssignment, Long> {

    List<DeliveryAssignment> findByOrderId(Long orderId);

    List<DeliveryAssignment> findByDeliveryPartnerId(Long deliveryPartnerId);

    List<DeliveryAssignment> findByAssignmentStatus(AssignmentStatus assignmentStatus);

    boolean existsByOrderIdAndDeliveryPartnerId(
            Long orderId, Long deliveryPartnerId);
}
