
package com.homebite.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.homebite.backend.entity.Dish.FoodType;
import com.homebite.backend.entity.Dish.PreparationType;

public class DishRequestDTO {

    @NotNull(message = "Category ID is required")
    @Min(value = 1, message = "Category ID must be positive")
    private Long categoryId;

    @NotBlank(message = "Dish name is required")
    @Size(max = 150, message = "Dish name cannot exceed 150 characters")
    private String dishName;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @Size(max = 500, message = "Image URL cannot exceed 500 characters")
    private String imageUrl;

    @NotNull(message = "Food type is required")
    private FoodType foodType;

    private PreparationType preparationType = PreparationType.MADE_TO_ORDER;

    @Min(value = 0, message = "Available quantity cannot be negative")
    private Integer availableQuantity;

    @Min(value = 1, message = "Preparation time must be at least 1 minute")
    private Integer preparationTime = 30;

    private Boolean isAvailable = true;

    public DishRequestDTO() {
    }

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
}
