
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.Dish;

@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {

    List<Dish> findByCategoryId(Long categoryId);

    List<Dish> findByIsAvailableTrue();

    List<Dish> findByCategoryIdAndIsAvailableTrue(Long categoryId);

    List<Dish> findByFoodType(Dish.FoodType foodType);

    boolean existsByCategoryId(Long categoryId);
}
