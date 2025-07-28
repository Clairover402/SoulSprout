package com.future.service;

import com.future.domain.ChatMessage;
import com.future.domain.ChatRoom;
import com.future.domain.Result;

import java.util.List;

public interface ChatService {
    //聊天消息相关操作
    /**
     * 保存聊天消息到缓存
     */
    void saveChatMessage(ChatMessage chatMessage);
    /**
     * 从缓存中获取聊天信息
     */
    ChatMessage getChatMessage(long roomId,long messageId);
    //聊天室成员相关操作
    /**
     *保存聊天室成员到缓存
     */
    void saveChatRoomMember(long roomId, List<Long>userIds);
    //聊天室相关操作
    /**
     * 保存聊天室信息到缓存
     */
    void saveChatRoom(ChatRoom chatroom);
    /**
     * 从缓存中获取聊天室信息
     */
    void getChatRoom(long roomId);

    Result getOrCreatePrivateChatRoom( Long userIdB);
    Result creatChatRoom(Long userId,Long classId);
}
