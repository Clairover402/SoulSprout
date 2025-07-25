package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatMessage;
import com.future.domain.ChatRoomMember;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;
@Component
@Slf4j
/**
 * 消息处理器
 */
public class ChatWebSocketHandler extends TextWebSocketHandler {
    /**
     * 成功建立连接后触发
     * 初始化用户会话、记录日志、加入在线列表
     * @param session
     * @throws Exception
     */

    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private ChatService chatService;

    //存储用户会话
    private final Map<Long,WebSocketSession> userSessions=new HashMap<>();
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        //获取用户id
        Long userId = (Long) session.getAttributes().get("userId");
        if(userId==null)
        {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("未认证用户"));
            return;
        }
        userSessions.put(userId,session);
    }

    /**
     *处理消息
     * @param session
     * @param message
     * @throws Exception
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        //发送人的id
        Long senderId= SecurityUtils.getCurrentUserId();
        if(message instanceof TextMessage)
        {
            String text= ((TextMessage)message).getPayload();
            ChatMessage chatMessage = objectMapper.readValue(text, ChatMessage.class);
            chatMessage.setSenderId(senderId);
            chatMessage.setSendTime(new Date());
            long roomId=chatMessage.getChatRoomId();
            long messageId=chatMessage.getId();
            // 1. 先存数据库（持久化，确保消息不丢失）
            chatMessageMapper.insert(chatMessage);

            // 2. 再存Redis（缓存，加速查询）
            chatService.saveChatMessage(chatMessage);
            chatService.getChatMessage(roomId,messageId);

        }

        }

    /**
     * 传输层发生错误时触发
     * @param session
     * @param exception
     * @throws Exception
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        super.handleTransportError(session, exception);
        // 1. 获取用户ID（从Session属性中）
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            log.error("WebSocket传输错误：无法获取用户ID，Session: {}", session.getId());
            return;
        }

        // 2. 记录错误日志（包含用户ID和异常信息）
        log.error("WebSocket传输错误 - 用户ID: {}, Session: {}, 异常: {}", userId, session.getId(), exception.getMessage(), exception);

    }

    /**
     * 连接关闭后触发
     * @param session
     * @param status
     * @throws Exception
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 1. 获取用户ID
        Long userId = (Long) session.getAttributes().get("userId");

        if (userId == null) {
            log.warn("WebSocket连接关闭：无法获取用户ID，Session: {}, 状态码: {}", session.getId(), status);
            return;
        }

        // 2. 记录连接关闭日志（包含用户ID和状态码）
        log.info("WebSocket连接关闭 - 用户ID: {}, Session: {}, 状态码: {}", userId, session.getId(), status);
        ChatRoomMember chatRoomMember = chatRoomMemberMapper.selectById(userId);
        chatRoomMember.setIsOnline(1);
    }
}
