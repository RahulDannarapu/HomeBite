
package com.homebite.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.homebite.backend.entity.Dish.FoodType;
import com.homebite.backend.entity.Dish.PreparationType;

public class DishResponseDTO {

    private Long dishId;
    private Long categoryId;
    private String dishName;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private FoodType foodType;
    private PreparationType preparationType;
    private Integer availableQuantity;
    private Integer preparationTime;
    private Boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DishResponseDTO() {
    }

    public DishResponseDTO(
            Long dishId,
            Long categoryId,
            String dishName,
            String description,
            BigDecimal price,
            String imageUrl,
            FoodType foodType,
            PreparationType preparationType,
            Integer availableQuantity,
            Integer preparationTime,
            Boolean isAvailable,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.dishId = dishId;
        this.categoryId = categoryId;
        this.dishName = dishName;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.foodType = foodType;
        this.preparationType = preparationType;
        this.availableQuantity = availableQuantity;
        this.preparationTime = preparationTime;
        this.isAvailable = isAvailable;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getDishId() { return dishId; }
    public void setDishId(Long dishId) { this.dishId = dishId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public FoodType getFoodType() { return foodType; }
    public void setFoodType(FoodType foodType) { this.foodType = foodType; }

    public PreparationType getPreparationType() { return preparationType; }
    public void setPreparationType(PreparationType preparationType) {
        this.preparationType = preparationType;
    }

    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getPreparationTime() { return preparationTime; }
    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
