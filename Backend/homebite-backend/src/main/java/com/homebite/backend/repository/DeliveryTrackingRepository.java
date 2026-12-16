
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DeliveryTracking;
import com.homebite.backend.entity.DeliveryTracking.DeliveryStatus;

@Repository
public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTracking, Long> {

    List<DeliveryTracking> findByOrderId(Long orderId);

    List<DeliveryTracking> findByDeliveryPartnerId(Long deliveryPartnerId);

    List<DeliveryTracking> findByDeliveryStatus(DeliveryStatus deliveryStatus);
}
