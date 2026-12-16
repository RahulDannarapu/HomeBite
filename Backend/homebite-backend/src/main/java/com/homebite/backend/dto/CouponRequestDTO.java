package com.homebite.backend.dto;

import java.math.BigDecimal;

import java.time.LocalDateTime;

import com.homebite.backend.entity.Coupon;

import jakarta.validation.constraints.DecimalMin;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;

public class CouponRequestDTO {

    @NotBlank(message = "Coupon code is required")

    @Size(max = 50)

    private String couponCode;

    @Size(max = 255)

    private String description;

    @NotNull(message = "Discount type is required")

    private Coupon.DiscountType discountType;

    @NotNull(message = "Discount value is required")

    @DecimalMin(value = "0.00", inclusive = false)

    private BigDecimal discountValue;

    @DecimalMin(value = "0.00")

    private BigDecimal minimumOrderAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00")

    private BigDecimal maximumDiscount;

    private Integer usageLimit;

    @NotNull(message = "Valid from date is required")

    private LocalDateTime validFrom;

    @NotNull(message = "Valid until date is required")

    private LocalDateTime validUntil;

    private Boolean isActive = true;

    public String getCouponCode() {

        return couponCode;

    }

    public void setCouponCode(String couponCode) {

        this.couponCode = couponCode;

    }

    public String getDescription() {

        return description;

    }

    public void setDescription(String description) {

        this.description = description;

    }

    public Coupon.DiscountType getDiscountType() {

        return discountType;

    }

    public void setDiscountType(Coupon.DiscountType discountType) {

        this.discountType = discountType;

    }

    public BigDecimal getDiscountValue() {

        return discountValue;

    }

    public void setDiscountValue(BigDecimal discountValue) {

        this.discountValue = discountValue;

    }

    public BigDecimal getMinimumOrderAmount() {

        return minimumOrderAmount;

    }

    public void setMinimumOrderAmount(BigDecimal minimumOrderAmount) {

        this.minimumOrderAmount = minimumOrderAmount;

    }

    public BigDecimal getMaximumDiscount() {

        return maximumDiscount;

    }

    public void setMaximumDiscount(BigDecimal maximumDiscount) {

        this.maximumDiscount = maximumDiscount;

    }

    public Integer getUsageLimit() {

        return usageLimit;

    }

    public void setUsageLimit(Integer usageLimit) {

        this.usageLimit = usageLimit;

    }

    public LocalDateTime getValidFrom() {

        return validFrom;

    }

    public void setValidFrom(LocalDateTime validFrom) {

        this.validFrom = validFrom;

    }

    public LocalDateTime getValidUntil() {

        return validUntil;

    }

    public void setValidUntil(LocalDateTime validUntil) {

        this.validUntil = validUntil;

    }

    public Boolean getIsActive() {

        return isActive;

    }

    public void setIsActive(Boolean isActive) {

        this.isActive = isActive;

    }

}