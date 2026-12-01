
package com.chatbot.chatbot_backend.repository;

import com.chatbot.chatbot_backend.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message> findByConversation_IdOrderByCreatedAtAsc(
            Long conversationId
    );
}
