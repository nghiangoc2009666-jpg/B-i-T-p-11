package com.example.chat;

import java.util.*;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class ChatController {
    private final ChatService service;
    private final SimpMessagingTemplate broker;

    public ChatController(ChatService service, SimpMessagingTemplate broker) {
        this.service = service;
        this.broker = broker;
    }

    @MessageMapping("/chat/{roomId}")
    public void send(@DestinationVariable String roomId, ChatMessage message) {
        ChatMessage saved = service.save(roomId, message);
        broker.convertAndSend("/topic/room/" + roomId, saved);
        broker.convertAndSend("/topic/rooms", Map.of("roomId", roomId));
    }

    @GetMapping("/api/rooms")
    @ResponseBody
    public Set<String> rooms() {
        return service.roomIds();
    }

    @GetMapping("/api/rooms/{roomId}")
    @ResponseBody
    public List<ChatMessage> history(@PathVariable String roomId) {
        return service.history(roomId);
    }
}
