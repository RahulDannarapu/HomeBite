
package com.homebite.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DishImage;

@Repository
public interface DishImageRepository extends JpaRepository<DishImage, Long> {

    List<DishImage> findByDishIdOrderByDisplayOrderAsc(Long dishId);

    Optional<DishImage> findByDishIdAndIsPrimaryTrue(Long dishId);

    List<DishImage> findByDishId(Long dishId);

    boolean existsByDishId(Long dishId);

    long countByDishId(Long dishId);
}
