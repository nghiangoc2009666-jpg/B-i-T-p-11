package com.example.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.lang.reflect.Type;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WebSocketTest {
    @LocalServerPort
    int port;

    @Test
    void guiVaNhanTinNhanQuaWebSocket() throws Exception {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new MappingJackson2MessageConverter());
        StompSession session = client
                .connectAsync("ws://localhost:" + port + "/ws/websocket", new StompSessionHandlerAdapter() {})
                .get(5, TimeUnit.SECONDS);

        BlockingQueue<ChatMessage> inbox = new LinkedBlockingQueue<>();
        session.subscribe("/topic/room/test", new StompFrameHandler() {
            public Type getPayloadType(StompHeaders headers) { return ChatMessage.class; }
            public void handleFrame(StompHeaders headers, Object payload) { inbox.add((ChatMessage) payload); }
        });
        Thread.sleep(500); // chờ server đăng ký subscription

        session.send("/app/chat/test", new ChatMessage("An", "Xin chào", 0));
        ChatMessage received = inbox.poll(5, TimeUnit.SECONDS);

        assertEquals("Xin chào", received.content());
        session.disconnect();
    }
}
