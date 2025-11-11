package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import com.example.demo.service.ChatService;

import java.util.*;

@CrossOrigin
@RestController
@RequestMapping("/api")
public class Controller {
    private final ChatService chatService;

    public Controller(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/{userId}")
    public Map<String, String> findMatch(@PathVariable String userId) {
        Optional<String> chatIdOpt = chatService.getChatId(userId);
        if (chatIdOpt.isPresent()) {
            return Map.of("status", "matched", "chatId", chatIdOpt.get());
        }
        chatIdOpt = chatService.matchUsers(userId);
        return chatIdOpt
                .map(chatId -> Map.of("status", "matched", "chatId", chatId))
                .orElse(Map.of("status", "waiting"));
    }

    @GetMapping("/anon")
    public String getMethodName() {
        return chatService.getUserId();
    }
    
    @DeleteMapping("/{userId}")
    public Map<String, String> leaveChat(@PathVariable String userId) {
        chatService.destroyChat(userId);
        chatService.leaveQueue(userId);
        return Map.of("status", "left");
    }

    @GetMapping("/verify")
    public Map<String,Boolean> validateMessageSender(@RequestParam String userId, @RequestParam String chatId){
        boolean isValid=chatService.validateMessageSender(userId, chatId);
        return Map.of("isValid",isValid);
    }
}
