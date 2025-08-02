package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.domain.ChatMessage;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.User;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class WebSocketSessionManager {
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ObjectMapper objectMapper;
    private final Map<Long, WebSocketSession> userSessionMap=new ConcurrentHashMap<>();

    /**
     * 存储用户会话
     * @param userId
     * @param session
     */
    public void addSession(Long userId, WebSocketSession session)
    {
        if (userId == null || session == null) {
            return;
        }
        // 关闭旧会话（避免重连导致的会话堆积）
        WebSocketSession oldSession = userSessionMap.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            try {
                oldSession.close(CloseStatus.NORMAL.withReason("用户重连，关闭旧会话"));
                log.info("用户重连，关闭旧会话，userId:{}", userId);
            } catch (IOException e) {
                log.error("关闭旧会话失败，userId:{}", userId, e);
            }
        }
        userSessionMap.put(userId, session);
    }

    /**
     * 移除用户会话
     */
    public void removeSession(Long userId)
    {
        WebSocketSession session = userSessionMap.remove(userId);
        if (session != null && session.isOpen()) {
            try {
                session.close(CloseStatus.NORMAL.withReason("用户主动离线"));
                log.info("移除并关闭会话，userId:{}", userId);
            } catch (IOException e) {
                log.error("关闭会话失败，userId:{}", userId, e);
            }
        }
    }
    /**
     * 根据用户id获取用户会话
     *
     * @return
     */
    public WebSocketSession getSession(Long userId)
    {
        return userSessionMap.get(userId);

    }
    /**
     * 获取用户是否在线
     * @param userId 用户ID
     * @return 是否在线
     */
    public boolean isUserOnline(Long userId) {
        WebSocketSession session = userSessionMap.get(userId);
        return session != null && session.isOpen();
    }
    /**
     * 向指定用户发送消息
     */
    public void sendMessageToUser(Long userId,  ChatMessage message) throws IOException {
        WebSocketSession session = getSession(userId);
        if (session != null && session.isOpen()) {
            String textMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(textMessage));
            log.info("消息已发送给在线用户，userId:{}", userId);
        } else {
            log.info("用户离线，消息将存储为离线消息，userId:{}", userId);
            // 不需要在这里处理离线消息，因为saveChatMessage方法已经处理了
        }
    }
    /**
     * 广播消息到聊天室所有成员
     * @param roomId 聊天室ID
     * @param message 消息内容
     */
    public void broadcastToRoom(Long roomId, ChatMessage message) {
        List<Long> memberIds = chatRoomMemberMapper.selectUserIdByRoomId(roomId);
        for (Long memberId : memberIds) {
            if (!memberId.equals(message.getSenderId())) { // 不发送给自己
                try {
                    sendMessageToUser(memberId, message);
                } catch (IOException e) {
                    log.error("向用户发送消息失败，userId:{}", memberId, e);
                    // 消息发送失败，由于saveChatMessage已经处理了离线消息，这里不需要额外处理
                }
            }
        }
    }
}
