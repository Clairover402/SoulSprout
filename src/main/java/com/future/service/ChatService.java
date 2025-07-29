package com.future.service;

import com.future.domain.ChatMessage;
import com.future.domain.ChatRoom;
import com.future.domain.Result;
import com.future.domain.User;
import io.swagger.models.auth.In;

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
    Result getChatMessage(Long roomId,Long messageId);
    /**
     * 获取聊天室历史消息(分页）
     */
    Result getHistoryMessages(Long roomId,Integer pageNum,Integer pageSize);
    /**
     * 处理离线消息(用户上线时调用)
     */
    Result syncOffLineMessages(Long userId);
    //聊天室成员相关操作
    /**
     *保存聊天室成员到缓存
     */
    void saveChatRoomMember(Long roomId, List<Long>userIds);
    /**
     * 获取聊天室成员列表
     */
    Result getRoomMembers(Long roomId);
    /**
     * 向聊天室添加成员
     */
    Result addRoomMember(Long roomId,List<Long>userIds);
    /**
     * 从聊天室移除成员(群聊管理员功能）
     */
    Result removeRoomMember(Long userId,Long roomId);
    //未读消息操作
    /**
     * 获取用户在指定聊天室的未读消息
     */
    Result getUnrendCountByRoom(Long userId,Long roomId);
    /**
     * 获取用户所有聊天室的未读消息数(用户首页红点提示)
     */
    Result getAllUnreadCounts(Long userId);
    /**
     * 清零用户在指定聊天室的未读消息数(进入聊天室时调用)
     */
    Result clearUnReadCount(Long userId,Long roomId);
    //聊天室相关操作
    /**
     * 保存聊天室信息到缓存和数据库
     */
    void saveChatRoom(ChatRoom chatroom);
    /**
     * 从缓存中获取聊天室信息
     */
    Result getChatRoom(Long roomId);

    /**
     * 获取用户加入的所有聊天室
     * @param userId
     * @return
     */
    Result getUserChatRoom(Long userId);

    /**
     * 创建或获取私聊房间(1对1聊天)
     * @param userIdB
     * @return
     */
    Result getOrCreatePrivateChatRoom( Long userIdB);

    /**
     * 创建群聊房间(基于班级)
     * @param userId
     * @param classId
     * @return
     */
    Result creatChatRoom(Long userId,Long classId);
    //在线状态操作
    /**
     * 更新用户的在线状态
     */
    Result updateUserOnlineStatus(Long userId, Integer inOnline);
    /**
     * 获取指定用户的在线状态
     */
    Result getUserOnlineStatus(Long userId);
}
