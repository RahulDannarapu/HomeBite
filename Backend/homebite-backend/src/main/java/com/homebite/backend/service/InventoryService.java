
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.InventoryRequestDTO;
import com.homebite.backend.dto.InventoryResponseDTO;
import com.homebite.backend.entity.Inventory;
import com.homebite.backend.repository.DishRepository;
import com.homebite.backend.repository.InventoryRepository;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final DishRepository dishRepository;

    public InventoryService(InventoryRepository inventoryRepository,
                            DishRepository dishRepository) {
        this.inventoryRepository = inventoryRepository;
        this.dishRepository = dishRepository;
    }

    private InventoryResponseDTO convertToDTO(Inventory inventory) {
        InventoryResponseDTO dto = new InventoryResponseDTO();

        dto.setInventoryId(inventory.getInventoryId());
        dto.setDishId(inventory.getDishId());
        dto.setAvailableQuantity(inventory.getAvailableQuantity());
        dto.setReservedQuantity(inventory.getReservedQuantity());
        dto.setLowStockThreshold(inventory.getLowStockThreshold());
        dto.setLastUpdated(inventory.getLastUpdated());

        return dto;
    }

    private void validateDish(Long dishId) {
        if (!dishRepository.existsById(dishId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Dish not found");
        }
    }

    @Transactional
    public InventoryResponseDTO addInventory(InventoryRequestDTO request) {

        validateDish(request.getDishId());

        if (inventoryRepository.existsByDishId(request.getDishId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Inventory already exists for this dish");
        }

        Inventory inventory = new Inventory();

        inventory.setDishId(request.getDishId());
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setReservedQuantity(request.getReservedQuantity());
        inventory.setLowStockThreshold(
            request.getLowStockThreshold() != null
                ? request.getLowStockThreshold() : 5);

        return convertToDTO(inventoryRepository.save(inventory));
    }

    public List<InventoryResponseDTO> getAllInventory() {
        return inventoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public InventoryResponseDTO getInventoryById(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Inventory not found"));

        return convertToDTO(inventory);
    }

    public InventoryResponseDTO getInventoryByDishId(Long dishId) {
        Inventory inventory = inventoryRepository.findByDishId(dishId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Inventory not found for this dish"));

        return convertToDTO(inventory);
    }

    @Transactional
    public InventoryResponseDTO updateInventory(
            Long inventoryId, InventoryRequestDTO request) {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Inventory not found"));

        validateDish(request.getDishId());

        if (!inventory.getDishId().equals(request.getDishId())
                && inventoryRepository.existsByDishId(request.getDishId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Inventory already exists for this dish");
        }

        inventory.setDishId(request.getDishId());
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setReservedQuantity(request.getReservedQuantity());

        inventory.setLowStockThreshold(
            request.getLowStockThreshold() != null
                ? request.getLowStockThreshold() : 5);

        return convertToDTO(inventoryRepository.save(inventory));
    }

    @Transactional
    public void deleteInventory(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Inventory not found"));

        inventoryRepository.delete(inventory);
    }
}
