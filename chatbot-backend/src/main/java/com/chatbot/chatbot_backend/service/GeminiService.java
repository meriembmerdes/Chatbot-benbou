
package com.chatbot.chatbot_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class GeminiService {

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-3.8-flash}")
    private String model;

    private final ObjectMapper mapper = new ObjectMapper();

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    public String generateAnswer(String prompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "La cle API Gemini n'est pas configuree."
            );
        }

        try {
            ObjectNode body = mapper.createObjectNode();
            ArrayNode contents = body.putArray("contents");

            ObjectNode content = contents.addObject();
            content.put("role", "user");
            content.putArray("parts")
                    .addObject()
                    .put("text", prompt);

            ObjectNode generationConfig =
                    body.putObject("generationConfig");

            generationConfig.put("maxOutputTokens", 2048);

            String encodedKey = URLEncoder.encode(
                    apiKey, StandardCharsets.UTF_8
            );

            String url = "https://generativelanguage.googleapis.com/"
                    + "v1beta/models/" + model
                    + ":generateContent?key=" + encodedKey;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(body)
                    ))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            JsonNode root = mapper.readTree(response.body());

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {

                String errorMessage = root.path("error")
                        .path("message")
                        .asText("Erreur HTTP " + response.statusCode());

                throw new IllegalStateException(
                        "Erreur Gemini : " + errorMessage
                );
            }

            JsonNode textNode = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode()
                    || textNode.asText().isBlank()) {
                throw new IllegalStateException(
                        "Gemini n'a retourne aucune reponse."
                );
            }

            return textNode.asText();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "La requete Gemini a ete interrompue."
            );
        } catch (Exception e) {
            if (e instanceof IllegalStateException) {
                throw (IllegalStateException) e;
            }

            throw new IllegalStateException(
                    "Impossible de communiquer avec Gemini : "
                            + e.getMessage(),
                    e
            );
        }
    }
}
