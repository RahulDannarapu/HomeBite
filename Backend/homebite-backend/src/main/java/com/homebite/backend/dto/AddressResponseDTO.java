
package com.homebite.backend.dto;

import java.time.LocalDateTime;

public class AddressResponseDTO {

    private Long addressId;
    private Long userId;
    private String addressLabel;
    private String recipientName;
    private String phone;
    private String addressLine;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private Boolean isDefault;
    private LocalDateTime createdAt;

    public AddressResponseDTO() {
    }

    public AddressResponseDTO(
            Long addressId,
            Long userId,
            String addressLabel,
            String recipientName,
            String phone,
            String addressLine,
            String landmark,
            String city,
            String state,
            String postalCode,
            Boolean isDefault,
            LocalDateTime createdAt) {

        this.addressId = addressId;
        this.userId = userId;
        this.addressLabel = addressLabel;
        this.recipientName = recipientName;
        this.phone = phone;
        this.addressLine = addressLine;
        this.landmark = landmark;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.isDefault = isDefault;
        this.createdAt = createdAt;
    }

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getAddressLabel() {
        return addressLabel;
    }

    public void setAddressLabel(String addressLabel) {
        this.addressLabel = addressLabel;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
