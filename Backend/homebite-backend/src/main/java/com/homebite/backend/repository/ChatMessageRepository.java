
package com.homebite.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.ChatMessage;
import com.homebite.backend.entity.ChatMessage.MessageType;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversationIdOrderBySentAtAsc(Long conversationId);

    List<ChatMessage> findBySenderId(Long senderId);

    List<ChatMessage> findByConversationIdAndIsReadFalse(Long conversationId);

    List<ChatMessage> findByConversationIdAndMessageType(
            Long conversationId, MessageType messageType);

    long countByConversationIdAndIsReadFalse(Long conversationId);
}
