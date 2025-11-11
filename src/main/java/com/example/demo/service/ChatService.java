package com.example.demo.service;

import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final Deque<String> waitingUsers = new ConcurrentLinkedDeque<>();
    private final Map<String,String> userChats = new ConcurrentHashMap<>();

    public synchronized Optional<String> matchUsers(String userId) {
        if (waitingUsers.contains(userId)) {
            return Optional.empty();
        }

        if (waitingUsers.isEmpty()) {
            waitingUsers.addLast(userId);
            return Optional.empty();
        }

        String partnerId = waitingUsers.pollFirst();

        if (partnerId == null || partnerId.equals(userId)) {
            waitingUsers.addLast(userId);
            return Optional.empty();
        }

        String chatId = UUID.randomUUID().toString();
        userChats.put(userId, chatId);
        userChats.put(partnerId, chatId);

        return Optional.of(chatId);
    }

    public Optional<String> getChatId(String userId){
        return Optional.ofNullable(userChats.get(userId));
    }

    public void destroyChat(String userId){
        String chatId=userChats.get(userId);
        if(chatId!=null){
            userChats.entrySet().removeIf(entry -> entry.getValue().equals(chatId));
            userChats.remove(userId);
        }
    }

    public void leaveQueue(String userId){
        waitingUsers.remove(userId);
    }

    public String getUserId(){
        return UUID.randomUUID().toString();
    }

    public boolean validateMessageSender(String userId, String chatId){
        String assignedChatId=userChats.get(userId);
        return chatId.equals(assignedChatId);
    }
}
