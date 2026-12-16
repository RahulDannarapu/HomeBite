
package com.homebite.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);

    List<Order> findByStatus(Order.OrderStatus status);

    boolean existsByOrderNumber(String orderNumber);
}

