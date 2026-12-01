package com.chatbot.chatbot_backend.soap;

import com.chatbot.chatbot_backend.dto.MessageResponse;
import com.chatbot.chatbot_backend.security.FirebaseAuthService;
import com.chatbot.chatbot_backend.service.ConversationService;
import com.google.firebase.auth.FirebaseToken;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;

@Endpoint
public class ConversationEndpoint {

    private static final String NAMESPACE = "http://chatbot.com/soap";

    private final FirebaseAuthService firebaseAuthService;
    private final ConversationService conversationService;

    public ConversationEndpoint(
            FirebaseAuthService firebaseAuthService,
            ConversationService conversationService) {
        this.firebaseAuthService = firebaseAuthService;
        this.conversationService = conversationService;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "ConversationHistoryRequest")
    @ResponsePayload
    public ConversationHistoryResponse getConversationHistory(
            @RequestPayload ConversationHistoryRequest request) {

        if (request.getFirebaseIdToken() == null
                || request.getFirebaseIdToken().isBlank()) {
            throw new IllegalArgumentException("Le token Firebase est obligatoire.");
        }

        if (request.getConversationId() == null) {
            throw new IllegalArgumentException("L'identifiant de conversation est obligatoire.");
        }

        FirebaseToken token = firebaseAuthService.verifyToken(
                request.getFirebaseIdToken()
        );

        String firebaseUid = token.getUid();

        List<MessageResponse> messages = conversationService.getMessages(
                request.getConversationId(),
                firebaseUid
        );

        ConversationHistoryResponse response = new ConversationHistoryResponse();

        response.setMessages(
                messages.stream()
                        .map(message -> new SoapMessage(
                                message.getId(),
                                message.getRole(),
                                message.getContent(),
                                message.getCreatedAt()
                        ))
                        .toList()
        );

        return response;
    }
}
