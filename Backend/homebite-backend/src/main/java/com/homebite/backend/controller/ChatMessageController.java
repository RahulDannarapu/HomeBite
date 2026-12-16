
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

import com.homebite.backend.dto.ChatMessageRequestDTO;
import com.homebite.backend.dto.ChatMessageResponseDTO;
import com.homebite.backend.entity.ChatMessage.MessageType;
import com.homebite.backend.service.ChatMessageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat-messages")
public class ChatMessageController {

    private final ChatMessageService messageService;

    public ChatMessageController(ChatMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<ChatMessageResponseDTO> sendMessage(
            @Valid @RequestBody ChatMessageRequestDTO request) {

        return new ResponseEntity<>(
                messageService.sendMessage(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ChatMessageResponseDTO>> getAllMessages() {

        return ResponseEntity.ok(messageService.getAllMessages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatMessageResponseDTO> getMessageById(
            @PathVariable Long id) {

        return ResponseEntity.ok(messageService.getMessageById(id));
    }

    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<List<ChatMessageResponseDTO>> getMessagesByConversation(
            @PathVariable Long conversationId) {

        return ResponseEntity.ok(
                messageService.getMessagesByConversation(conversationId));
    }

    @GetMapping("/sender/{senderId}")
    public ResponseEntity<List<ChatMessageResponseDTO>> getMessagesBySender(
            @PathVariable Long senderId) {

        return ResponseEntity.ok(
                messageService.getMessagesBySender(senderId));
    }

    @GetMapping("/conversation/{conversationId}/unread")
    public ResponseEntity<List<ChatMessageResponseDTO>> getUnreadMessages(
            @PathVariable Long conversationId) {

        return ResponseEntity.ok(
                messageService.getUnreadMessages(conversationId));
    }

    @GetMapping("/conversation/{conversationId}/type")
    public ResponseEntity<List<ChatMessageResponseDTO>> getMessagesByType(
            @PathVariable Long conversationId,
            @RequestParam MessageType messageType) {

        return ResponseEntity.ok(
                messageService.getMessagesByType(conversationId, messageType));
    }

    @GetMapping("/conversation/{conversationId}/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long conversationId) {

        return ResponseEntity.ok(
                messageService.getUnreadCount(conversationId));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ChatMessageResponseDTO> markAsRead(
            @PathVariable Long id) {

        return ResponseEntity.ok(messageService.markAsRead(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long id) {

        messageService.deleteMessage(id);

        return ResponseEntity.noContent().build();
    }
}
