
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DishCustomization;

@Repository
public interface DishCustomizationRepository
        extends JpaRepository<DishCustomization, Long> {

    List<DishCustomization> findByDishId(Long dishId);

    List<DishCustomization> findByDishIdAndIsAvailableTrue(Long dishId);

    boolean existsByDishId(Long dishId);
}
