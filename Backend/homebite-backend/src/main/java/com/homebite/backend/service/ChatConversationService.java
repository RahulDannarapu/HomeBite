
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.ChatConversationRequestDTO;
import com.homebite.backend.dto.ChatConversationResponseDTO;
import com.homebite.backend.entity.ChatConversation;
import com.homebite.backend.entity.ChatConversation.ConversationStatus;
import com.homebite.backend.repository.ChatConversationRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class ChatConversationService {

    private final ChatConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public ChatConversationService(
            ChatConversationRepository conversationRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private ChatConversationResponseDTO convertToDTO(ChatConversation conversation) {

        ChatConversationResponseDTO dto = new ChatConversationResponseDTO();

        dto.setId(conversation.getId());
        dto.setOrderId(conversation.getOrderId());
        dto.setCustomerId(conversation.getCustomerId());
        dto.setAdminId(conversation.getAdminId());
        dto.setConversationStatus(conversation.getConversationStatus());
        dto.setCreatedAt(conversation.getCreatedAt());
        dto.setUpdatedAt(conversation.getUpdatedAt());

        return dto;
    }

    @Transactional
    public ChatConversationResponseDTO createConversation(ChatConversationRequestDTO request) {

        if (!userRepository.existsById(request.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found");
        }

        if (request.getAdminId() != null
                && !userRepository.existsById(request.getAdminId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin not found");
        }

        if (request.getOrderId() != null) {

            var order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Order not found"));

            if (!order.getCustomerId().equals(request.getCustomerId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Order does not belong to the specified customer");
            }
        }

        ChatConversation conversation = new ChatConversation();

        conversation.setOrderId(request.getOrderId());
        conversation.setCustomerId(request.getCustomerId());
        conversation.setAdminId(request.getAdminId());

        conversation.setConversationStatus(
                request.getConversationStatus() != null
                        ? request.getConversationStatus()
                        : ConversationStatus.OPEN);

        return convertToDTO(conversationRepository.save(conversation));
    }

    public List<ChatConversationResponseDTO> getAllConversations() {

        return conversationRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ChatConversationResponseDTO getConversationById(Long id) {

        ChatConversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conversation not found"));

        return convertToDTO(conversation);
    }

    public List<ChatConversationResponseDTO> getConversationsByCustomer(Long customerId) {

        return conversationRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatConversationResponseDTO> getConversationsByAdmin(Long adminId) {

        return conversationRepository.findByAdminId(adminId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatConversationResponseDTO> getConversationsByOrder(Long orderId) {

        return conversationRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ChatConversationResponseDTO> getConversationsByStatus(
            ConversationStatus status) {

        return conversationRepository.findByConversationStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ChatConversationResponseDTO updateConversationStatus(
            Long id, ConversationStatus status) {

        ChatConversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conversation not found"));

        conversation.setConversationStatus(status);

        return convertToDTO(conversationRepository.save(conversation));
    }

    @Transactional
    public void deleteConversation(Long id) {

        if (!conversationRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Conversation not found");
        }

        conversationRepository.deleteById(id);
    }
}
