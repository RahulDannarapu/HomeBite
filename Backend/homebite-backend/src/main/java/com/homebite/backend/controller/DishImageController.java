
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.DishImageRequestDTO;
import com.homebite.backend.dto.DishImageResponseDTO;
import com.homebite.backend.service.DishImageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dish-images")
public class DishImageController {

    private final DishImageService dishImageService;

    public DishImageController(DishImageService dishImageService) {
        this.dishImageService = dishImageService;
    }

    @PostMapping
    public ResponseEntity<DishImageResponseDTO> createImage(
            @Valid @RequestBody DishImageRequestDTO request) {

        return new ResponseEntity<>(
                dishImageService.createImage(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<DishImageResponseDTO>> getAllImages() {
        return ResponseEntity.ok(dishImageService.getAllImages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DishImageResponseDTO> getImageById(
            @PathVariable Long id) {
        return ResponseEntity.ok(dishImageService.getImageById(id));
    }

    @GetMapping("/dish/{dishId}")
    public ResponseEntity<List<DishImageResponseDTO>> getImagesByDishId(
            @PathVariable Long dishId) {
        return ResponseEntity.ok(dishImageService.getImagesByDishId(dishId));
    }

    @GetMapping("/dish/{dishId}/primary")
    public ResponseEntity<DishImageResponseDTO> getPrimaryImage(
            @PathVariable Long dishId) {
        return ResponseEntity.ok(dishImageService.getPrimaryImage(dishId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DishImageResponseDTO> updateImage(
            @PathVariable Long id,
            @Valid @RequestBody DishImageRequestDTO request) {
        return ResponseEntity.ok(dishImageService.updateImage(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id) {
        dishImageService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }
}
