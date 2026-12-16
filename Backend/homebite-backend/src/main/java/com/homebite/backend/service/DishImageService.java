
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.homebite.backend.dto.DishImageRequestDTO;
import com.homebite.backend.dto.DishImageResponseDTO;
import com.homebite.backend.entity.DishImage;
import com.homebite.backend.repository.DishImageRepository;
import com.homebite.backend.repository.DishRepository;

@Service
public class DishImageService {

    private final DishImageRepository dishImageRepository;
    private final DishRepository dishRepository;

    public DishImageService(
            DishImageRepository dishImageRepository,
            DishRepository dishRepository) {
        this.dishImageRepository = dishImageRepository;
        this.dishRepository = dishRepository;
    }

    @Transactional
    public DishImageResponseDTO createImage(DishImageRequestDTO request) {

        if (!dishRepository.existsById(request.getDishId())) {
            throw new RuntimeException("Dish not found");
        }

        boolean isPrimary = Boolean.TRUE.equals(request.getIsPrimary());

        if (isPrimary) {
            List<DishImage> existingImages =
                    dishImageRepository.findByDishId(request.getDishId());

            for (DishImage image : existingImages) {
                image.setIsPrimary(false);
            }

            dishImageRepository.saveAll(existingImages);
        }

        DishImage image = new DishImage();
        image.setDishId(request.getDishId());
        image.setImageUrl(request.getImageUrl());
        image.setIsPrimary(isPrimary);
        image.setDisplayOrder(
                request.getDisplayOrder() == null ? 0 : request.getDisplayOrder());

        return convertToResponse(dishImageRepository.save(image));
    }

    public List<DishImageResponseDTO> getAllImages() {
        return dishImageRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public DishImageResponseDTO getImageById(Long id) {
        DishImage image = dishImageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dish image not found"));

        return convertToResponse(image);
    }

    public List<DishImageResponseDTO> getImagesByDishId(Long dishId) {

        if (!dishRepository.existsById(dishId)) {
            throw new RuntimeException("Dish not found");
        }

        return dishImageRepository.findByDishIdOrderByDisplayOrderAsc(dishId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public DishImageResponseDTO getPrimaryImage(Long dishId) {

        if (!dishRepository.existsById(dishId)) {
            throw new RuntimeException("Dish not found");
        }

        DishImage image = dishImageRepository.findByDishIdAndIsPrimaryTrue(dishId)
                .orElseThrow(() -> new RuntimeException("Primary image not found"));

        return convertToResponse(image);
    }

    @Transactional
    public DishImageResponseDTO updateImage(Long id, DishImageRequestDTO request) {

        DishImage image = dishImageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dish image not found"));

        if (!dishRepository.existsById(request.getDishId())) {
            throw new RuntimeException("Dish not found");
        }

        boolean isPrimary = Boolean.TRUE.equals(request.getIsPrimary());

        if (isPrimary) {
            List<DishImage> existingImages =
                    dishImageRepository.findByDishId(request.getDishId());

            for (DishImage existing : existingImages) {
                if (!existing.getId().equals(id)) {
                    existing.setIsPrimary(false);
                }
            }

            dishImageRepository.saveAll(existingImages);
        }

        image.setDishId(request.getDishId());
        image.setImageUrl(request.getImageUrl());
        image.setIsPrimary(isPrimary);
        image.setDisplayOrder(
                request.getDisplayOrder() == null ? 0 : request.getDisplayOrder());

        return convertToResponse(dishImageRepository.save(image));
    }

    public void deleteImage(Long id) {

        if (!dishImageRepository.existsById(id)) {
            throw new RuntimeException("Dish image not found");
        }

        dishImageRepository.deleteById(id);
    }

    private DishImageResponseDTO convertToResponse(DishImage image) {

        DishImageResponseDTO response = new DishImageResponseDTO();

        response.setId(image.getId());
        response.setDishId(image.getDishId());
        response.setImageUrl(image.getImageUrl());
        response.setIsPrimary(image.getIsPrimary());
        response.setDisplayOrder(image.getDisplayOrder());
        response.setCreatedAt(image.getCreatedAt());

        return response;
    }
}
