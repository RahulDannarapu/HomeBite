
package com.homebite.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.homebite.backend.entity.Order;

public class OrderRequestDTO {

    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be positive")
    private Long customerId;

    @Min(value = 1, message = "Delivery address ID must be positive")
    private Long deliveryAddressId;

    @Min(value = 1, message = "Delivery slot ID must be positive")
    private Long deliverySlotId;

    @NotNull(message = "Order type is required")
    private Order.OrderType orderType;

    @DecimalMin(value = "0.00", message = "Delivery charge cannot be negative")
    private BigDecimal deliveryCharge = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Delivery tip cannot be negative")
    private BigDecimal deliveryTip = BigDecimal.ZERO;

    @Min(value = 1, message = "Coupon ID must be positive")
    private Long couponId;

    @Size(max = 255, message = "Delivery instructions cannot exceed 255 characters")
    private String deliveryInstructions;

    @Size(max = 50, message = "Preferred slot cannot exceed 50 characters")
    private String preferredSlot;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getDeliveryAddressId() {
        return deliveryAddressId;
    }

    public void setDeliveryAddressId(Long deliveryAddressId) {
        this.deliveryAddressId = deliveryAddressId;
    }

    public Long getDeliverySlotId() {
        return deliverySlotId;
    }

    public void setDeliverySlotId(Long deliverySlotId) {
        this.deliverySlotId = deliverySlotId;
    }

    public Order.OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(Order.OrderType orderType) {
        this.orderType = orderType;
    }

    public BigDecimal getDeliveryCharge() {
        return deliveryCharge;
    }

    public void setDeliveryCharge(BigDecimal deliveryCharge) {
        this.deliveryCharge = deliveryCharge;
    }

    public BigDecimal getDeliveryTip() {
        return deliveryTip;
    }

    public void setDeliveryTip(BigDecimal deliveryTip) {
        this.deliveryTip = deliveryTip;
    }

    public Long getCouponId() {
        return couponId;
    }

    public void setCouponId(Long couponId) {
        this.couponId = couponId;
    }

    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getPreferredSlot() {
        return preferredSlot;
    }

    public void setPreferredSlot(String preferredSlot) {
        this.preferredSlot = preferredSlot;
    }
}
