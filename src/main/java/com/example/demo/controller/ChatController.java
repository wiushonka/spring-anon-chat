package com.example.demo.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.example.demo.model.Message;

@Controller
public class ChatController {
    
    private SimpMessagingTemplate  messagingTemplate;

    public ChatController(SimpMessagingTemplate  messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat")
    public void send(Message message) throws Exception {
        messagingTemplate.convertAndSend("/topic/messages/" + message.getChatId(), message);
    }
}
