
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.ChatMessageRequestDTO;
import com.homebite.backend.dto.ChatMessageResponseDTO;
import com.homebite.backend.entity.ChatMessage;
import com.homebite.backend.entity.ChatMessage.MessageType;
import com.homebite.backend.entity.ChatConversation;
import com.homebite.backend.repository.ChatMessageRepository;
import com.homebite.backend.repository.ChatConversationRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public ChatMessageService(
            ChatMessageRepository messageRepository,
            ChatConversationRepository conversationRepository,
            UserRepository userRepository) {

        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    private ChatMessageResponseDTO convertToDTO(ChatMessage message) {

        ChatMessageResponseDTO dto = new ChatMessageResponseDTO();

        dto.setId(message.getId());
        dto.setConversationId(message.getConversationId());
        dto.setSenderId(message.getSenderId());
        dto.setMessage(message.getMessage());
        dto.setMessageType(message.getMessageType());
        dto.setIsRead(message.getIsRead());
        dto.setSentAt(message.getSentAt());

        return dto;
    }

    @Transactional
    public ChatMessageResponseDTO sendMessage(ChatMessageRequestDTO request) {

        ChatConversation conversation = conversationRepository.findById(
                request.getConversationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conversation not found"));

        if (!userRepository.existsById(request.getSenderId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Sender not found");
        }

        if (conversation.getConversationStatus()
                != ChatConversation.ConversationStatus.OPEN) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot send messages in a closed conversation");
        }

        if (!conversation.getCustomerId().equals(request.getSenderId())
                && !request.getSenderId().equals(conversation.getAdminId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Sender does not belong to this conversation");
        }

        ChatMessage message = new ChatMessage();

        message.setConversationId(request.getConversationId());
        message.setSenderId(request.getSenderId());
        message.setMessage(request.getMessage());
        message.setMessageType(
                request.getMessageType() != null
                        ? request.getMessageType()
                        : MessageType.TEXT);
        message.setIsRead(false);

        return convertToDTO(messageRepository.save(message));
    }

    public List<ChatMessageResponseDTO> getAllMessages() {

        return messageRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ChatMessageResponseDTO getMessageById(Long id) {

        ChatMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Message not found"));

        return convertToDTO(message);
    }

    public List<ChatMessageResponseDTO> getMessagesByConversation(Long conversationId) {

        return messageRepository.findByConversationIdOrderBySentAtAsc(conversationId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatMessageResponseDTO> getMessagesBySender(Long senderId) {

        return messageRepository.findBySenderId(senderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatMessageResponseDTO> getUnreadMessages(Long conversationId) {

        return messageRepository.findByConversationIdAndIsReadFalse(conversationId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatMessageResponseDTO> getMessagesByType(
            Long conversationId, MessageType messageType) {

        return messageRepository.findByConversationIdAndMessageType(
                conversationId, messageType)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(Long conversationId) {

        return messageRepository.countByConversationIdAndIsReadFalse(conversationId);
    }

    @Transactional
    public ChatMessageResponseDTO markAsRead(Long id) {

        ChatMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Message not found"));

        message.setIsRead(true);

        return convertToDTO(messageRepository.save(message));
    }

    @Transactional
    public void deleteMessage(Long id) {

        if (!messageRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Message not found");
        }

        messageRepository.deleteById(id);
    }
}
