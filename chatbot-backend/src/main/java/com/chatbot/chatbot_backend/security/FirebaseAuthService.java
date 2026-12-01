
package com.chatbot.chatbot_backend.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.stereotype.Service;

@Service
public class FirebaseAuthService {

    public FirebaseToken verifyToken(String idToken) {

        try {
            return FirebaseAuth.getInstance().verifyIdToken(idToken);

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Token Firebase invalide ou expiré."
            );
        }
    }
}

