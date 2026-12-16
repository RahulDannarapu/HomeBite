
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DishCustomizationRequestDTO;
import com.homebite.backend.dto.DishCustomizationResponseDTO;
import com.homebite.backend.entity.DishCustomization;
import com.homebite.backend.repository.DishCustomizationRepository;
import com.homebite.backend.repository.DishRepository;

@Service
public class DishCustomizationService {

    private final DishCustomizationRepository customizationRepository;
    private final DishRepository dishRepository;

    public DishCustomizationService(
            DishCustomizationRepository customizationRepository,
            DishRepository dishRepository) {

        this.customizationRepository = customizationRepository;
        this.dishRepository = dishRepository;
    }

    // Convert entity into response DTO
    private DishCustomizationResponseDTO convertToDTO(
            DishCustomization customization) {

        return new DishCustomizationResponseDTO(
                customization.getCustomizationId(),
                customization.getDishId(),
                customization.getCustomizationName(),
                customization.getAdditionalPrice(),
                customization.getIsAvailable(),
                customization.getCreatedAt()
        );
    }

    // Validate whether the dish exists
    private void validateDish(Long dishId) {

        if (!dishRepository.existsById(dishId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Dish not found"
            );
        }
    }

    // Add a new customization
    @Transactional
    public DishCustomizationResponseDTO addCustomization(
            DishCustomizationRequestDTO request) {

        validateDish(request.getDishId());

        DishCustomization customization = new DishCustomization();

        customization.setDishId(request.getDishId());
        customization.setCustomizationName(request.getCustomizationName());

        customization.setAdditionalPrice(
                request.getAdditionalPrice() != null
                        ? request.getAdditionalPrice()
                        : BigDecimal.ZERO
        );

        customization.setIsAvailable(
                request.getIsAvailable() != null
                        ? request.getIsAvailable()
                        : true
        );

        DishCustomization savedCustomization =
                customizationRepository.save(customization);

        return convertToDTO(savedCustomization);
    }

    // Get all customizations
    public List<DishCustomizationResponseDTO> getAllCustomizations() {

        return customizationRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get customization by ID
    public DishCustomizationResponseDTO getCustomizationById(
            Long customizationId) {

        DishCustomization customization =
                customizationRepository.findById(customizationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customization not found"
                        ));

        return convertToDTO(customization);
    }

    // Get all customizations belonging to a dish
    public List<DishCustomizationResponseDTO> getCustomizationsByDishId(
            Long dishId) {

        validateDish(dishId);

        return customizationRepository.findByDishId(dishId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get only available customizations belonging to a dish
    public List<DishCustomizationResponseDTO> getAvailableCustomizationsByDishId(
            Long dishId) {

        validateDish(dishId);

        return customizationRepository.findByDishIdAndIsAvailableTrue(dishId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Update an existing customization
    @Transactional
    public DishCustomizationResponseDTO updateCustomization(
            Long customizationId,
            DishCustomizationRequestDTO request) {

        DishCustomization customization =
                customizationRepository.findById(customizationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customization not found"
                        ));

        validateDish(request.getDishId());

        customization.setDishId(request.getDishId());
        customization.setCustomizationName(request.getCustomizationName());

        if (request.getAdditionalPrice() != null) {
            customization.setAdditionalPrice(request.getAdditionalPrice());
        }

        if (request.getIsAvailable() != null) {
            customization.setIsAvailable(request.getIsAvailable());
        }

        DishCustomization updatedCustomization =
                customizationRepository.save(customization);

        return convertToDTO(updatedCustomization);
    }

    // Delete a customization
    @Transactional
    public void deleteCustomization(Long customizationId) {

        DishCustomization customization =
                customizationRepository.findById(customizationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customization not found"
                        ));

        try {
            customizationRepository.delete(customization);
            customizationRepository.flush();

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this customization because it is referenced by other records."
            );
        }
    }
}
