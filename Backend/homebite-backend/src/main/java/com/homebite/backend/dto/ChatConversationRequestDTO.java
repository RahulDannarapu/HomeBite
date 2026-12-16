
package com.homebite.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.homebite.backend.entity.ChatConversation.ConversationStatus;

public class ChatConversationRequestDTO {

    @Positive
    private Long orderId;

    @NotNull
    @Positive
    private Long customerId;

    @Positive
    private Long adminId;

    private ConversationStatus conversationStatus = ConversationStatus.OPEN;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public ConversationStatus getConversationStatus() {
        return conversationStatus;
    }

    public void setConversationStatus(ConversationStatus conversationStatus) {
        this.conversationStatus = conversationStatus;
    }
}
