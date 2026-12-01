
package com.chatbot.chatbot_backend.controller;

import com.chatbot.chatbot_backend.dto.ChatRequest;
import com.chatbot.chatbot_backend.dto.ChatResponse;
import com.chatbot.chatbot_backend.security.FirebaseAuthService;
import com.chatbot.chatbot_backend.service.ChatService;
import com.google.firebase.auth.FirebaseToken;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger logger =
            LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;
    private final FirebaseAuthService firebaseAuthService;

    public ChatController(
            ChatService chatService,
            FirebaseAuthService firebaseAuthService
    ) {
        this.chatService = chatService;
        this.firebaseAuthService = firebaseAuthService;
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,
            @Valid @RequestBody ChatRequest request
    ) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentification requise."));
        }

        String idToken = authorization.substring(7);

        FirebaseToken firebaseToken;

        try {
            firebaseToken =
                    firebaseAuthService.verifyToken(idToken);
        } catch (Exception e) {
            logger.error("Erreur authentification Firebase", e);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Session Firebase invalide ou expirée."
                    ));
        }

        try {
            ChatResponse response = chatService.sendMessage(
                    firebaseToken.getUid(),
                    request
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            logger.error("Erreur lors de la génération de la réponse Gemini", e);

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "error", "Une erreur est survenue lors de la génération de la réponse.",
                            "details", e.getMessage() != null
                                    ? e.getMessage()
                                    : "Erreur inconnue"
                    ));
        }
    }
}
