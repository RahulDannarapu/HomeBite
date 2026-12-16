
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.ChatConversation;
import com.homebite.backend.entity.ChatConversation.ConversationStatus;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    List<ChatConversation> findByCustomerId(Long customerId);

    List<ChatConversation> findByAdminId(Long adminId);

    List<ChatConversation> findByOrderId(Long orderId);

    List<ChatConversation> findByConversationStatus(ConversationStatus conversationStatus);

    List<ChatConversation> findByCustomerIdAndConversationStatus(
            Long customerId, ConversationStatus conversationStatus);
}
