
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.Refund;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByPaymentId(Long paymentId);

    List<Refund> findByOrderId(Long orderId);

    List<Refund> findByRefundStatus(Refund.RefundStatus refundStatus);

    boolean existsByPaymentId(Long paymentId);
}
