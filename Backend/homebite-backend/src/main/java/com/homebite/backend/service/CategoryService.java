
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.CategoryRequestDTO;
import com.homebite.backend.dto.CategoryResponseDTO;
import com.homebite.backend.entity.Category;
import com.homebite.backend.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Convert Category entity into response DTO
    private CategoryResponseDTO convertToDTO(Category category) {

        return new CategoryResponseDTO(
                category.getCategoryId(),
                category.getCategoryName(),
                category.getDescription(),
                category.getImageUrl(),
                category.getIsActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    // Add a new category
    @Transactional
    public CategoryResponseDTO addCategory(CategoryRequestDTO request) {

        if (categoryRepository.existsByCategoryName(
                request.getCategoryName())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        Category category = new Category();

        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setIsActive(
                request.getIsActive() != null
                        ? request.getIsActive()
                        : true
        );

        Category savedCategory = categoryRepository.save(category);

        return convertToDTO(savedCategory);
    }

    // Get all categories (including inactive categories for admin)
    public List<CategoryResponseDTO> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get only active categories for customers
    public List<CategoryResponseDTO> getActiveCategories() {

        return categoryRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get category by ID
    public CategoryResponseDTO getCategoryById(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        return convertToDTO(category);
    }

    // Update an existing category
    @Transactional
    public CategoryResponseDTO updateCategory(
            Long categoryId,
            CategoryRequestDTO request) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        // Check whether another category already uses this name
        categoryRepository.findByCategoryName(request.getCategoryName())
                .ifPresent(existingCategory -> {

                    if (!existingCategory.getCategoryId().equals(categoryId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Category name already exists"
                        );
                    }
                });

        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());

        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }

        Category updatedCategory = categoryRepository.save(category);

        return convertToDTO(updatedCategory);
    }

    // Soft delete a category safely
    @Transactional
    public void deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        // Deactivate instead of physically deleting.
        // This preserves linked dishes and order history.
        category.setIsActive(false);

        categoryRepository.save(category);
    }
}
