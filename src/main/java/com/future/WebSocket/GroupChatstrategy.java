package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatMessage;
import com.future.domain.ChatRoomMember;
import com.future.domain.DTO.MessageDTO;
import com.future.domain.LoginUserDetails;
import com.future.domain.User;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import com.future.service.ChatMemberService;
import com.future.service.ChatMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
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
public class GroupChatstrategy implements Chatstrategy {
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private WebSocketSessionManager webSocketSessionManager;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ChatMessageService messageService;
    @Autowired
    private UserMapper userMapper;

    @Override
    public void handleMessage(WebSocketSession session, ChatMessage message) {
        try {
            Long chatRoomId = message.getChatRoomId();
            Long roomId=message.getChatRoomId();
            Long senderId=message.getSenderId();
            Long userId = (Long) session.getAttributes().get("userId");
            User user = userMapper.selectById(userId);
            List<ChatRoomMember> chatRoomMembers = chatRoomMemberMapper.selectMembersByRoomId(chatRoomId);

            if (chatRoomMembers == null || chatRoomMembers.isEmpty()) {
                log.warn("聊天室没有成员{}", chatRoomId);
                return;
            }
            // 1. 先保存消息到数据库和缓存
            MessageDTO messageDTO = new MessageDTO();
            BeanUtils.copyProperties(message, messageDTO);
            messageDTO.setSenderName(user.getUsername());
            messageDTO.setSenderAvatar(user.getAvatar());
            messageDTO.setSenderId(senderId.toString());
            messageDTO.setChatRoomId(roomId.toString());
            messageService.saveChatMessage(messageDTO);
            //发送消息
            webSocketSessionManager.broadcastToRoom(chatRoomId, messageDTO);
        } catch (Exception e) {
            log.error("群聊消息处理失败", e);
        }
    }
}
