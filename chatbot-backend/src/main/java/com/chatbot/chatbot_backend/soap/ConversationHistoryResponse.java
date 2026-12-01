package com.chatbot.chatbot_backend.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "ConversationHistoryResponse", namespace = "http://chatbot.com/soap")
@XmlAccessorType(XmlAccessType.FIELD)
public class ConversationHistoryResponse {

    private List<SoapMessage> messages = new ArrayList<>();

    public List<SoapMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<SoapMessage> messages) {
        this.messages = messages;
    }
}
