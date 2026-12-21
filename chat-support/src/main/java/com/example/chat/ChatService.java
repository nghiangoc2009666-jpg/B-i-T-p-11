package com.example.chat;

import java.util.*;
import java.util.concurrent.*;
import org.springframework.stereotype.Service;

/** Lưu lịch sử chat trong bộ nhớ (mất khi tắt server). */
@Service
public class ChatService {
    private final Map<String, List<ChatMessage>> rooms = new ConcurrentHashMap<>();

    public ChatMessage save(String roomId, ChatMessage m) {
        if (m.content() == null || m.content().isBlank() || m.content().length() > 500) {
            throw new IllegalArgumentException("Tin nhắn phải từ 1 đến 500 ký tự");
        }
        String sender = m.sender() == null || m.sender().isBlank() ? "Khách" : m.sender().trim();
        ChatMessage saved = new ChatMessage(sender, m.content().trim(), System.currentTimeMillis());
        rooms.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(saved);
        return saved;
    }

    public List<ChatMessage> history(String roomId) {
        return rooms.getOrDefault(roomId, List.of());
    }

    public Set<String> roomIds() {
        return rooms.keySet();
    }
}
