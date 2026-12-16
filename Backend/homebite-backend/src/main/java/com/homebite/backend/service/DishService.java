
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DishRequestDTO;
import com.homebite.backend.dto.DishResponseDTO;
import com.homebite.backend.entity.Category;
import com.homebite.backend.entity.Dish;
import com.homebite.backend.repository.CategoryRepository;
import com.homebite.backend.repository.DishRepository;

@Service
public class DishService {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;

    public DishService(
            DishRepository dishRepository,
            CategoryRepository categoryRepository) {

        this.dishRepository = dishRepository;
        this.categoryRepository = categoryRepository;
    }

    // Convert Dish entity into response DTO
    private DishResponseDTO convertToDTO(Dish dish) {

        return new DishResponseDTO(
                dish.getDishId(),
                dish.getCategoryId(),
                dish.getDishName(),
                dish.getDescription(),
                dish.getPrice(),
                dish.getImageUrl(),
                dish.getFoodType(),
                dish.getPreparationType(),
                dish.getAvailableQuantity(),
                dish.getPreparationTime(),
                dish.getIsAvailable(),
                dish.getCreatedAt(),
                dish.getUpdatedAt()
        );
    }

    // Validate whether the category exists and is active
    private void validateCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot add a dish to an inactive category"
            );
        }
    }

    // Add a new dish
    @Transactional
    public DishResponseDTO addDish(DishRequestDTO request) {

        validateCategory(request.getCategoryId());

        Dish dish = new Dish();

        dish.setCategoryId(request.getCategoryId());
        dish.setDishName(request.getDishName());
        dish.setDescription(request.getDescription());
        dish.setPrice(request.getPrice());
        dish.setImageUrl(request.getImageUrl());
        dish.setFoodType(request.getFoodType());

        dish.setPreparationType(
                request.getPreparationType() != null
                        ? request.getPreparationType()
                        : Dish.PreparationType.MADE_TO_ORDER
        );

        dish.setAvailableQuantity(request.getAvailableQuantity());

        dish.setPreparationTime(
                request.getPreparationTime() != null
                        ? request.getPreparationTime()
                        : 30
        );

        dish.setIsAvailable(
                request.getIsAvailable() != null
                        ? request.getIsAvailable()
                        : true
        );

        Dish savedDish = dishRepository.save(dish);

        return convertToDTO(savedDish);
    }

    // Get all dishes
    public List<DishResponseDTO> getAllDishes() {

        return dishRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get all available dishes
    public List<DishResponseDTO> getAvailableDishes() {

        return dishRepository.findByIsAvailableTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get dish by ID
    public DishResponseDTO getDishById(Long dishId) {

        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dish not found"
                ));

        return convertToDTO(dish);
    }

    // Get dishes by category
    public List<DishResponseDTO> getDishesByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }

        return dishRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get available dishes by category
    public List<DishResponseDTO> getAvailableDishesByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }

        return dishRepository.findByCategoryIdAndIsAvailableTrue(categoryId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Update an existing dish
    @Transactional
    public DishResponseDTO updateDish(
            Long dishId,
            DishRequestDTO request) {

        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dish not found"
                ));

        validateCategory(request.getCategoryId());

        dish.setCategoryId(request.getCategoryId());
        dish.setDishName(request.getDishName());
        dish.setDescription(request.getDescription());
        dish.setPrice(request.getPrice());
        dish.setImageUrl(request.getImageUrl());
        dish.setFoodType(request.getFoodType());

        if (request.getPreparationType() != null) {
            dish.setPreparationType(request.getPreparationType());
        }

        dish.setAvailableQuantity(request.getAvailableQuantity());

        if (request.getPreparationTime() != null) {
            dish.setPreparationTime(request.getPreparationTime());
        }

        if (request.getIsAvailable() != null) {
            dish.setIsAvailable(request.getIsAvailable());
        }

        Dish updatedDish = dishRepository.save(dish);

        return convertToDTO(updatedDish);
    }

    // Delete a dish safely
    @Transactional
    public void deleteDish(Long dishId) {

        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dish not found"
                ));

        try {
            dishRepository.delete(dish);
            dishRepository.flush();

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this dish because it is referenced by other records."
            );
        }
    }
}
