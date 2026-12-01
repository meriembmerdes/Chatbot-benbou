
package com.chatbot.chatbot_backend.repository;

import com.chatbot.chatbot_backend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findByFirebaseUidOrderByUpdatedAtDesc(
            String firebaseUid
    );

    Optional<Conversation> findByIdAndFirebaseUid(
            Long id,
            String firebaseUid
    );
}
