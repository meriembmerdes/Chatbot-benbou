
package com.chatbot.chatbot_backend.controller;

import com.chatbot.chatbot_backend.security.FirebaseAuthService;
import com.google.firebase.auth.FirebaseToken;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class FirebaseAuthController {

    private final FirebaseAuthService authService;

    public FirebaseAuthController(FirebaseAuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization) {

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(
                    Map.of("error", "Token Firebase manquant.")
            );
        }

        try {
            FirebaseToken token = authService.verifyToken(
                    authorization.substring(7)
            );

            return ResponseEntity.ok(Map.of(
                    "uid", token.getUid(),
                    "email", token.getEmail() == null
                            ? "" : token.getEmail(),
                    "name", token.getName() == null
                            ? "" : token.getName()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(
                    Map.of("error", "Token invalide ou expiré.")
            );
        }
    }
}
