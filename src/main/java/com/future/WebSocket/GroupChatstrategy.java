package com.future.WebSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.domain.ChatMessage;
import com.future.domain.ChatRoomMember;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;

/**
 * 群聊
 */
@Slf4j
@Component
public class GroupChatstrategy implements Chatstrategy{
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private WebSocketSessionManager webSocketSessionManager;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private ChatService chatService;
    @Override
    public void handleMessage(WebSocketSession session, ChatMessage message) {
        try {
            Long chatRoomId = message.getChatRoomId();
            message.setIsRead(0);
            List<ChatRoomMember> chatRoomMembers = chatRoomMemberMapper.selectMembersByRoomId(chatRoomId);

            if (chatRoomMembers == null || chatRoomMembers.isEmpty()) {
                log.warn("聊天室没有成员{}", chatRoomId);
                return;
            }
            // 1. 先保存消息到数据库和缓存
            chatService.saveChatMessage(message);
            // 2. 序列化消息为JSON
            String messageJson = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(messageJson);
            // 3. 广播消息给所有群成员（除了发送者自己）
            for (ChatRoomMember roommember : chatRoomMembers) {
                if (roommember.getUserId().equals(message.getSenderId())) {
                    continue; // 跳过发送者自己
                }

                Long receiverId = roommember.getUserId();
                WebSocketSession receiverSession = webSocketSessionManager.getSession(receiverId);
                if (receiverSession != null && receiverSession.isOpen()) {
                    // 如果用户在线，实时发送消息
                    receiverSession.sendMessage(textMessage);
                    log.info("群聊消息实时发送成功，sender:{} -> receiver:{}", message.getSenderId(), receiverId);
                } else {
                    // 如果用户离线，消息已由saveChatMessage方法处理为离线消息，无需额外操作
                    log.info("群聊接收者离线，消息已存储为离线消息，receiver:{}", receiverId);
                }
            }
        } catch (Exception e) {
            log.error("群聊消息处理失败", e);
        }}}
