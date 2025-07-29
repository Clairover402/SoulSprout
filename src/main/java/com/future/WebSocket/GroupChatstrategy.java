package com.future.WebSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    @Override
    public void handleMessage(WebSocketSession session, ChatMessage message) {
        try{
        Long chatRoomId = message.getChatRoomId();
        List<ChatRoomMember> chatRoomMembers = chatRoomMemberMapper.selectMembersByRoomId(chatRoomId);
        if(chatRoomMembers==null||chatRoomMembers.isEmpty())
        {
            log.warn("聊天室没有成员"+chatRoomId);
            return;
        }
        // 2. 序列化消息为JSON
            String messageJson = objectMapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(messageJson);
            for(ChatRoomMember roommember:chatRoomMembers)
            {
                if(roommember.getUserId().equals(message.getSenderId()))
                {
                    continue;
                }
                WebSocketSession reciveSession = webSocketSessionManager.getSession(roommember.getUserId());
                if(reciveSession!=null&&reciveSession.isOpen())
                {
                    reciveSession.sendMessage(textMessage);
                    chatMessageMapper.insert(message);
                    log.info("群聊消息发送成功",message.getChatRoomId(),message.getSenderId());
                }
            }
    }catch (Exception e)
        {
            log.error("群聊消息处理失败",e);
        }
}}
