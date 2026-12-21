package com.example.chat;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ChatServiceTest {
    private final ChatService service = new ChatService();

    @Test
    void luuTinNhanVaoLichSu() {
        service.save("r1", new ChatMessage("An", " Xin chào ", 0));
        assertEquals("Xin chào", service.history("r1").get(0).content());
        assertTrue(service.history("r2").isEmpty());
    }

    @Test
    void tuChoiTinNhanRong() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save("r1", new ChatMessage("An", "  ", 0)));
    }
}
