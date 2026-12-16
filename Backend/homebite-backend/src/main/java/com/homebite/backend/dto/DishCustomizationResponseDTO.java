
package com.homebite.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DishCustomizationResponseDTO {

    private Long customizationId;
    private Long dishId;
    private String customizationName;
    private BigDecimal additionalPrice;
    private Boolean isAvailable;
    private LocalDateTime createdAt;

    public DishCustomizationResponseDTO() {
    }

    public DishCustomizationResponseDTO(
            Long customizationId,
            Long dishId,
            String customizationName,
            BigDecimal additionalPrice,
            Boolean isAvailable,
            LocalDateTime createdAt) {

        this.customizationId = customizationId;
        this.dishId = dishId;
        this.customizationName = customizationName;
        this.additionalPrice = additionalPrice;
        this.isAvailable = isAvailable;
        this.createdAt = createdAt;
    }

    public Long getCustomizationId() { return customizationId; }
    public void setCustomizationId(Long customizationId) {
        this.customizationId = customizationId;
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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
