package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.domain.ChatMessage;
import com.future.domain.ChatRoomMember;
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
     *
     * @param session
     * @throws Exception
     */

    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PravateChatstrategy pravateChatstrategy;
    @Autowired
    private GroupChatstrategy groupChatstrategy;
    @Autowired
    private WebSocketSessionManager sessionManager;
    @Autowired
    private ChatService chatService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 获取用户id
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("未认证用户"));
            log.info("连接失败，连接用户未认证");
            return;
        }
        sessionManager.addSession(userId, session);
        log.info("连接成功，userId:{}", userId);
        // 用户上线，更新在线状态
        chatService.updateUserOnlineStatus(userId, 1);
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
       Long userId= (Long) session.getAttributes().get("userId");
        if(message instanceof TextMessage) {
            String text = ((TextMessage) message).getPayload();
            ChatMessage chatMessage = objectMapper.readValue(text, ChatMessage.class);
            chatMessage.setSendTime(new Date());
            chatMessage.setMessageType(1);
            chatMessage.setSenderId(userId);
            int count= chatRoomMemberMapper.countMembersByRoomId(chatMessage.getChatRoomId());
            if(count==2)
            {
                pravateChatstrategy.handleMessage(session,chatMessage);
                log.info("发送私信");
            }else if(count>=3)
            {
                groupChatstrategy.handleMessage(session,chatMessage);
            }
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
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            log.warn("连接关闭，无法获取用户ID，Session:{}", session.getId());
            return;
        }
        // 1. 移除会话
        sessionManager.removeSession(userId);
        // 2. 同步更新在线状态为离线（0）
        chatService.updateUserOnlineStatus(userId, 0);
        log.info("连接关闭，用户离线，userId:{}，status:{}", userId, status);
    }
    }