package com.future.WebSocket;

import com.future.domain.ChatMessage;
import org.springframework.web.socket.WebSocketSession;

public interface Chatstrategy {
    void handleMessage(WebSocketSession session, ChatMessage message);
}
