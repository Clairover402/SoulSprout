package com.future.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.domain.ChatMessage;
import com.future.domain.User;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.AdminMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketSessionManager {
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private AdminMapper userMapper;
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
        userSessionMap.put(userId,session);
    }

    /**
     * 移除用户会话
     */
    public void removeSession(Long userId)
    {
        userSessionMap.remove(userId);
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
     * 获取聊天室列表
     */
    public List<User> usersList(Long roomId)
    {
        return chatRoomMemberMapper.selectUsersByRoomId(roomId);
    }
    /**
     * 向指定用户发送消息
     */
    public void sendMessageToUser(Long userId,  ChatMessage message) throws IOException {
        WebSocketSession session= (WebSocketSession) getSession(userId);
        String textmessage=objectMapper.writeValueAsString(message);
        if(session!=null)
        {

            session.sendMessage(new TextMessage(textmessage));
        }
    }
}
