
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.DishRequestDTO;
import com.homebite.backend.dto.DishResponseDTO;
import com.homebite.backend.service.DishService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    // Add a new dish
    @PostMapping
    public ResponseEntity<DishResponseDTO> addDish(
            @Valid @RequestBody DishRequestDTO request) {

        DishResponseDTO savedDish = dishService.addDish(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedDish);
    }

    // Get all dishes
    @GetMapping
    public ResponseEntity<List<DishResponseDTO>> getAllDishes() {

        return ResponseEntity.ok(
                dishService.getAllDishes()
        );
    }

    // Get only available dishes
    @GetMapping("/available")
    public ResponseEntity<List<DishResponseDTO>> getAvailableDishes() {

        return ResponseEntity.ok(
                dishService.getAvailableDishes()
        );
    }

    // Get dish by ID
    @GetMapping("/{dishId}")
    public ResponseEntity<DishResponseDTO> getDishById(
            @PathVariable Long dishId) {

        return ResponseEntity.ok(
                dishService.getDishById(dishId)
        );
    }

    // Get dishes by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<DishResponseDTO>> getDishesByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                dishService.getDishesByCategory(categoryId)
        );
    }

    // Get available dishes by category
    @GetMapping("/category/{categoryId}/available")
    public ResponseEntity<List<DishResponseDTO>> getAvailableDishesByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                dishService.getAvailableDishesByCategory(categoryId)
        );
    }

    // Update an existing dish
    @PutMapping("/{dishId}")
    public ResponseEntity<DishResponseDTO> updateDish(
            @PathVariable Long dishId,
            @Valid @RequestBody DishRequestDTO request) {

        return ResponseEntity.ok(
                dishService.updateDish(dishId, request)
        );
    }

    // Delete a dish
    @DeleteMapping("/{dishId}")
    public ResponseEntity<Void> deleteDish(
            @PathVariable Long dishId) {

        dishService.deleteDish(dishId);

        return ResponseEntity.noContent().build();
    }
}
