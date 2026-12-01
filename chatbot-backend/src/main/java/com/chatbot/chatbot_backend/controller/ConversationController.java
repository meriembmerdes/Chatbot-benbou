
package com.chatbot.chatbot_backend.controller;

import com.chatbot.chatbot_backend.entity.Conversation;
import com.chatbot.chatbot_backend.security.FirebaseAuthService;
import com.chatbot.chatbot_backend.service.ConversationService;
import com.google.firebase.auth.FirebaseToken;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final FirebaseAuthService authService;

    public ConversationController(
            ConversationService conversationService,
            FirebaseAuthService authService
    ) {
        this.conversationService = conversationService;
        this.authService = authService;
    }

    private String getUid(String authorization) {
        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Token manquant.");
        }

        FirebaseToken token =
                authService.verifyToken(authorization.substring(7));

        return token.getUid();
    }

    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization
    ) {
        try {
            String uid = getUid(authorization);

            return ResponseEntity.ok(
                    conversationService.getConversations(uid)
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentification invalide ou expirée."
                    ));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,
            @RequestBody(required = false) Map<String, String> body
    ) {
        try {
            String uid = getUid(authorization);

            String title = body == null
                    ? null
                    : body.get("title");

            Conversation conversation =
                    conversationService.createConversation(uid, title);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "id", conversation.getId(),
                            "title", conversation.getTitle(),
                            "message", "Conversation créée."
                    )
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentification invalide ou expirée."
                    ));
        }
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<?> getMessages(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,
            @PathVariable Long id
    ) {
        String uid;

        try {
            uid = getUid(authorization);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentification invalide ou expirée."
                    ));
        }

        try {
            return ResponseEntity.ok(
                    conversationService.getMessages(id, uid)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization,
            @PathVariable Long id
    ) {
        String uid;

        try {
            uid = getUid(authorization);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentification invalide ou expirée."
                    ));
        }

        try {
            conversationService.deleteConversation(id, uid);

            return ResponseEntity.ok(
                    Map.of("message", "Conversation supprimée.")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
