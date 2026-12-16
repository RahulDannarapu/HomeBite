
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

import com.homebite.backend.dto.DishCustomizationRequestDTO;
import com.homebite.backend.dto.DishCustomizationResponseDTO;
import com.homebite.backend.service.DishCustomizationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dish-customizations")
public class DishCustomizationController {

    private final DishCustomizationService customizationService;

    public DishCustomizationController(
            DishCustomizationService customizationService) {

        this.customizationService = customizationService;
    }

    // Add a new customization
    @PostMapping
    public ResponseEntity<DishCustomizationResponseDTO> addCustomization(
            @Valid @RequestBody DishCustomizationRequestDTO request) {

        DishCustomizationResponseDTO savedCustomization =
                customizationService.addCustomization(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCustomization);
    }

    // Get all customizations
    @GetMapping
    public ResponseEntity<List<DishCustomizationResponseDTO>> getAllCustomizations() {

        return ResponseEntity.ok(
                customizationService.getAllCustomizations()
        );
    }

    // Get customization by ID
    @GetMapping("/{customizationId}")
    public ResponseEntity<DishCustomizationResponseDTO> getCustomizationById(
            @PathVariable Long customizationId) {

        return ResponseEntity.ok(
                customizationService.getCustomizationById(customizationId)
        );
    }

    // Get all customizations belonging to a dish
    @GetMapping("/dish/{dishId}")
    public ResponseEntity<List<DishCustomizationResponseDTO>> getCustomizationsByDishId(
            @PathVariable Long dishId) {

        return ResponseEntity.ok(
                customizationService.getCustomizationsByDishId(dishId)
        );
    }

    // Get only available customizations belonging to a dish
    @GetMapping("/dish/{dishId}/available")
    public ResponseEntity<List<DishCustomizationResponseDTO>> getAvailableCustomizationsByDishId(
            @PathVariable Long dishId) {

        return ResponseEntity.ok(
                customizationService.getAvailableCustomizationsByDishId(dishId)
        );
    }

    // Update a customization
    @PutMapping("/{customizationId}")
    public ResponseEntity<DishCustomizationResponseDTO> updateCustomization(
            @PathVariable Long customizationId,
            @Valid @RequestBody DishCustomizationRequestDTO request) {

        return ResponseEntity.ok(
                customizationService.updateCustomization(
                        customizationId, request)
        );
    }

    // Delete a customization
    @DeleteMapping("/{customizationId}")
    public ResponseEntity<Void> deleteCustomization(
            @PathVariable Long customizationId) {

        customizationService.deleteCustomization(customizationId);

        return ResponseEntity.noContent().build();
    }
}
