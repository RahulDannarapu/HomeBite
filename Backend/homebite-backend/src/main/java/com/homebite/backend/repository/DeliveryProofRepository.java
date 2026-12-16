
package com.homebite.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DeliveryProof;

@Repository
public interface DeliveryProofRepository extends JpaRepository<DeliveryProof, Long> {

    Optional<DeliveryProof> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    java.util.List<DeliveryProof> findByDeliveryPartnerId(Long deliveryPartnerId);
}
