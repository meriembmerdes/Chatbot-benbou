
package com.chatbot.chatbot_backend.service;

import com.chatbot.chatbot_backend.dto.ChatRequest;
import com.chatbot.chatbot_backend.dto.ChatResponse;
import com.chatbot.chatbot_backend.entity.Conversation;
import com.chatbot.chatbot_backend.entity.Message;
import com.chatbot.chatbot_backend.repository.ConversationRepository;
import com.chatbot.chatbot_backend.repository.MessageRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final GeminiService geminiService;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public ChatService(
            GeminiService geminiService,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository
    ) {
        this.geminiService = geminiService;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public ChatResponse sendMessage(String firebaseUid, ChatRequest request) {

        Conversation conversation;

        if (request.getConversationId() == null) {
            conversation = new Conversation();
            conversation.setFirebaseUid(firebaseUid);
            conversation.setTitle(
                    request.getMessage().length() > 50
                            ? request.getMessage().substring(0, 50)
                            : request.getMessage()
            );
            conversation = conversationRepository.save(conversation);

        } else {
            conversation = conversationRepository
                    .findByIdAndFirebaseUid(
                            request.getConversationId(),
                            firebaseUid
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Conversation introuvable."
                    ));
        }

        Message userMessage = new Message(
                "USER",
                request.getMessage().trim()
        );

        conversation.addMessage(userMessage);
        messageRepository.save(userMessage);

        List<Message> history =
                messageRepository.findByConversation_IdOrderByCreatedAtAsc(
                        conversation.getId()
                );

        StringBuilder prompt = new StringBuilder();

        prompt.append(
                "Tu es un assistant conversationnel utile, poli et professionnel.\n" +
                "Reponds dans la langue utilisee par l'utilisateur.\n" +
                "Donne des reponses claires, structurees et faciles a comprendre.\n" +
                "Si tu ne connais pas une information, dis-le honnetement.\n\n" +
                "Historique de la conversation :\n"
        );

        int start = Math.max(0, history.size() - 12);

        for (int i = start; i < history.size(); i++) {
            Message message = history.get(i);

            prompt.append("\n")
                    .append(message.getRole())
                    .append(" : ")
                    .append(message.getContent())
                    .append("\n");
        }

        prompt.append("\nASSISTANT :");

        String answer = geminiService.generateAnswer(
                prompt.toString()
        );

        Message assistantMessage = new Message(
                "ASSISTANT",
                answer
        );

        conversation.addMessage(assistantMessage);
        messageRepository.save(assistantMessage);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return new ChatResponse(
                conversation.getId(),
                assistantMessage.getId(),
                userMessage.getContent(),
                assistantMessage.getContent(),
                assistantMessage.getCreatedAt()
        );
    }
}
