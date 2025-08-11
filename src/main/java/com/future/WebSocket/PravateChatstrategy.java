package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatMessage;
import com.future.domain.DTO.MessageDTO;
import com.future.domain.LoginUserDetails;
import com.future.domain.User;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.service.ChatMemberService;
import com.future.service.ChatMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

/**
 * 私信
 */
@Component
@Slf4j
public class PravateChatstrategy implements Chatstrategy{
    @Autowired
    private WebSocketSessionManager webSocketSessionManager;
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ChatMessageService messageService;
    @Override
    public void handleMessage(WebSocketSession session, ChatMessage message) {
        //把消息存入数据库
        Long roomId=message.getChatRoomId();
        Long senderId=message.getSenderId();
        Long receiverId= getReceiverIdFromChatRoom(roomId, senderId);
        LoginUserDetails currentUser = SecurityUtils.getCurrentUser();
        User user = currentUser.getUser();
        if(receiverId==null||senderId==null)
        {
            log.error("消息参数不完整");
            return;
        }
        if(receiverId==null)
        {
            log.error("接收用户为空");
            return;
        }
        try {
            // 保存到数据库和缓存
            messageService.saveChatMessage(message);
            MessageDTO messageDTO=new MessageDTO();
            BeanUtils.copyProperties(message, messageDTO);
            messageDTO.setId(message.getId());
            messageDTO.setSenderName(user.getUsername());
            messageDTO.setSenderAvatar(user.getAvatar());
            // 尝试实时发送消息给接收者
            WebSocketSession receiverSession = webSocketSessionManager.getSession(receiverId);
            if (receiverSession != null && receiverSession.isOpen()) {
                String messageJson = objectMapper.writeValueAsString(messageDTO);
                receiverSession.sendMessage(new TextMessage(messageJson));
                log.info("单聊消息实时转发成功，sender:{} -> receiver:{}", senderId, receiverId);
            } else {
                log.info("接收者离线，消息已存储为离线消息，receiver:{}", receiverId);
                // 消息已由saveChatMessage方法处理为离线消息，无需额外操作
            }
        } catch (IOException e) {
            log.error("发送消息失败，sender:{} -> receiver:{}", senderId, receiverId, e);
            // 消息发送失败，但由于已保存到数据库，用户上线后仍能收到
        }


    }
    private Long getReceiverIdFromChatRoom(Long roomId,Long senderId) {
        List<Long> members = chatRoomMemberMapper.selectUserIdByRoomId(roomId);
        return members.stream()
                .filter(memberId -> !memberId.equals(senderId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("私聊房间必须包含至少2个成员"));

    }
}
