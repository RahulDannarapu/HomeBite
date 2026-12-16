
package com.homebite.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DishCustomizationRequestDTO {

    @NotNull(message = "Dish ID is required")
    private Long dishId;

    @NotBlank(message = "Customization name is required")
    @Size(max = 100, message = "Customization name cannot exceed 100 characters")
    private String customizationName;

    @DecimalMin(value = "0.00", message = "Additional price cannot be negative")
    private BigDecimal additionalPrice = BigDecimal.ZERO;

    private Boolean isAvailable = true;

    public DishCustomizationRequestDTO() {
    }

    public Long getDishId() { return dishId; }
    public void setDishId(Long dishId) { this.dishId = dishId; }

    public String getCustomizationName() { return customizationName; }
    public void setCustomizationName(String customizationName) {
        this.customizationName = customizationName;
    }

    public BigDecimal getAdditionalPrice() { return additionalPrice; }
    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}
