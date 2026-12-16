
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.ChatConversationRequestDTO;
import com.homebite.backend.dto.ChatConversationResponseDTO;
import com.homebite.backend.entity.ChatConversation.ConversationStatus;
import com.homebite.backend.service.ChatConversationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat-conversations")
public class ChatConversationController {

    private final ChatConversationService conversationService;

    public ChatConversationController(ChatConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public ResponseEntity<ChatConversationResponseDTO> createConversation(
            @Valid @RequestBody ChatConversationRequestDTO request) {

        return new ResponseEntity<>(
                conversationService.createConversation(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ChatConversationResponseDTO>> getAllConversations() {

        return ResponseEntity.ok(
                conversationService.getAllConversations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatConversationResponseDTO> getConversationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                conversationService.getConversationById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ChatConversationResponseDTO>> getConversationsByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                conversationService.getConversationsByCustomer(customerId));
    }

    @GetMapping("/admin/{adminId}")
    public ResponseEntity<List<ChatConversationResponseDTO>> getConversationsByAdmin(
            @PathVariable Long adminId) {

        return ResponseEntity.ok(
                conversationService.getConversationsByAdmin(adminId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ChatConversationResponseDTO>> getConversationsByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                conversationService.getConversationsByOrder(orderId));
    }

    @GetMapping("/status")
    public ResponseEntity<List<ChatConversationResponseDTO>> getConversationsByStatus(
            @RequestParam ConversationStatus status) {

        return ResponseEntity.ok(
                conversationService.getConversationsByStatus(status));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ChatConversationResponseDTO> updateConversationStatus(
            @PathVariable Long id,
            @RequestParam ConversationStatus status) {

        return ResponseEntity.ok(
                conversationService.updateConversationStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConversation(@PathVariable Long id) {

        conversationService.deleteConversation(id);

        return ResponseEntity.noContent().build();
    }
}
