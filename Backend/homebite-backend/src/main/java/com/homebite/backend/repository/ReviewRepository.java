
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByUserId(Long userId);

    List<Review> findByDishId(Long dishId);

    List<Review> findByOrderId(Long orderId);

    List<Review> findByIsVisibleTrue();

    boolean existsByUserIdAndDishIdAndOrderId(
            Long userId, Long dishId, Long orderId);
}
