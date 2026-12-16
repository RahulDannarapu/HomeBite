
package com.homebite.backend.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class KitchenSettingsRequestDTO {

    @NotBlank(message = "Kitchen name is required")
    @Size(max = 150)
    private String kitchenName;

    @Size(max = 20)
    private String contactPhone;

    private String address;

    private LocalTime openingTime;

    private LocalTime closingTime;

    @DecimalMin(value = "0.01", message = "Delivery radius must be positive")
    private BigDecimal deliveryRadiusKm = new BigDecimal("10.00");

    @DecimalMin(value = "0.00", message = "Delivery charge cannot be negative")
    private BigDecimal deliveryChargePerKm = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Minimum order amount cannot be negative")
    private BigDecimal minimumOrderAmount = BigDecimal.ZERO;

    private Boolean isOpen = true;

    private Boolean acceptsOrders = true;

    public String getKitchenName() {
        return kitchenName;
    }

    public void setKitchenName(String kitchenName) {
        this.kitchenName = kitchenName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public BigDecimal getDeliveryRadiusKm() {
        return deliveryRadiusKm;
    }

    public void setDeliveryRadiusKm(BigDecimal deliveryRadiusKm) {
        this.deliveryRadiusKm = deliveryRadiusKm;
    }

    public BigDecimal getDeliveryChargePerKm() {
        return deliveryChargePerKm;
    }

    public void setDeliveryChargePerKm(BigDecimal deliveryChargePerKm) {
        this.deliveryChargePerKm = deliveryChargePerKm;
    }

    public BigDecimal getMinimumOrderAmount() {
        return minimumOrderAmount;
    }

    public void setMinimumOrderAmount(BigDecimal minimumOrderAmount) {
        this.minimumOrderAmount = minimumOrderAmount;
    }

    public Boolean getIsOpen() {
        return isOpen;
    }

    public void setIsOpen(Boolean isOpen) {
        this.isOpen = isOpen;
    }

    public Boolean getAcceptsOrders() {
        return acceptsOrders;
    }

    public void setAcceptsOrders(Boolean acceptsOrders) {
        this.acceptsOrders = acceptsOrders;
    }
}
