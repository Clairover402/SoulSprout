package com.future.WebSocket;

import com.future.domain.ChatMessage;
import com.future.domain.ChatRoomMember;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 私信
 */
@Component
@Slf4j
public class PravateChatstrategy implements Chatstrategy{
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private WebSocketSessionManager webSocketSessionManager;
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Override
    public void handleMessage(WebSocketSession session, ChatMessage message) {
        //把消息存入数据库
        Long roomId=message.getChatRoomId();
        Long senderId=message.getSenderId();
        Long receiverId= getReceiverIdFromChatRoom(roomId, senderId);
        try {
            webSocketSessionManager.sendMessageToUser(receiverId,message);
            chatMessageMapper.insert(message);
            log.info("发送成功");
        } catch (IOException e) {
            log.info("未成功发送",e);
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
