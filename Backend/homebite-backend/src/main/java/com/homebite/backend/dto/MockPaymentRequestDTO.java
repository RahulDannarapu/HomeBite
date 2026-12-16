
package com.homebite.backend.dto;

import jakarta.validation.constraints.NotNull;

public class MockPaymentRequestDTO {

    @NotNull(message = "Payment result is required")
    private Boolean success;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }
}
