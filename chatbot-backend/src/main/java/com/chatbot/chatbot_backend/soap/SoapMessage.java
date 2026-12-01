package com.chatbot.chatbot_backend.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import java.time.LocalDateTime;

@XmlAccessorType(XmlAccessType.FIELD)
public class SoapMessage {

    private Long id;
    private String role;
    private String content;
    private String createdAt;

    public SoapMessage() {
    }

    public SoapMessage(Long id, String role, String content, LocalDateTime createdAt) {
        this.id = id;
        this.role = role;
        this.content = content;
        this.createdAt = createdAt == null ? null : createdAt.toString();
    }

    public Long getId() { return id; }
    public String getRole() { return role; }
    public String getContent() { return content; }
    public String getCreatedAt() { return createdAt; }
}
