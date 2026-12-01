package com.chatbot.chatbot_backend.service;

import com.chatbot.chatbot_backend.dto.MessageResponse;
import com.chatbot.chatbot_backend.dto.ConversationResponse;
import com.chatbot.chatbot_backend.entity.Conversation;
import com.chatbot.chatbot_backend.repository.ConversationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository repository;

    public ConversationService(ConversationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Conversation createConversation(String uid, String title) {
        Conversation conversation = new Conversation();
        conversation.setFirebaseUid(uid);
        conversation.setTitle(
                title == null || title.isBlank()
                        ? "Nouvelle conversation"
                        : title.trim()
        );

        return repository.save(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(String uid) {
        return repository.findByFirebaseUidOrderByUpdatedAtDesc(uid)
                .stream()
                .map(c -> new ConversationResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getCreatedAt(),
                        c.getUpdatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Conversation getOwnedConversation(Long id, String uid) {
        return repository.findByIdAndFirebaseUid(id, uid)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conversation introuvable."
                        )
                );
    }

    @Transactional
    public void deleteConversation(Long id, String uid) {
        Conversation conversation = getOwnedConversation(id, uid);
        repository.delete(conversation);
    }
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long conversationId, String uid) {

        Conversation conversation =
                getOwnedConversation(conversationId, uid);

        return conversation.getMessages()
                .stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();
    }
}
