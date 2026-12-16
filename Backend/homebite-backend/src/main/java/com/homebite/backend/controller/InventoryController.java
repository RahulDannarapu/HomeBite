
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

import com.homebite.backend.dto.InventoryRequestDTO;
import com.homebite.backend.dto.InventoryResponseDTO;
import com.homebite.backend.service.InventoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponseDTO> addInventory(
            @Valid @RequestBody InventoryRequestDTO request) {

        return new ResponseEntity<>(
                inventoryService.addInventory(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponseDTO>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<InventoryResponseDTO> getInventoryById(
            @PathVariable Long inventoryId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryById(inventoryId));
    }

    @GetMapping("/dish/{dishId}")
    public ResponseEntity<InventoryResponseDTO> getInventoryByDishId(
            @PathVariable Long dishId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByDishId(dishId));
    }

    @PutMapping("/{inventoryId}")
    public ResponseEntity<InventoryResponseDTO> updateInventory(
            @PathVariable Long inventoryId,
            @Valid @RequestBody InventoryRequestDTO request) {

        return ResponseEntity.ok(
                inventoryService.updateInventory(inventoryId, request));
    }

    @DeleteMapping("/{inventoryId}")
    public ResponseEntity<Void> deleteInventory(
            @PathVariable Long inventoryId) {

        inventoryService.deleteInventory(inventoryId);
        return ResponseEntity.noContent().build();
    }
}
