package com.future.controller;

import com.future.domain.Result;
import com.future.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "通信功能")
@RequestMapping("/chat")
public class ChatController {
    @Autowired
    private ChatService chatService;

    /**
     * 创建私聊
     * @param userId 要私聊对象的id
     * @return
     */
    @PostMapping("/insertPrivateChat")
    Result insertChatRoom(@RequestParam("userId") Long userId) {
        return chatService.getOrCreatePrivateChatRoom(userId);
    }

    /**
     * 老师创建群聊
     *
     * @return
     */
    @PostMapping("/creatChatRoom")
    Result creatChatRoom(@RequestParam("userId") Long userId, @RequestParam("classId") Long classId) {
        return chatService.creatChatRoom(userId, classId);
    }

    /**
     * 获取聊天室历史消息(分页)
     *
     * @param roomId   聊天室ID
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 历史消息列表
     */
    @GetMapping("/history")
    @ApiOperation("获取聊天室历史消息(分页)")
    public Result getHistoryMessages(
            @RequestParam Long roomId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return chatService.getHistoryMessages(roomId, pageNum, pageSize);
    }

    /**
     * 用户上线时同步离线消息
     *
     * @param userId 用户ID
     * @return 离线消息列表(按聊天室分组)
     */
    @GetMapping("/sync-offline")
    @ApiOperation("用户上线时同步离线消息")
    public Result syncOffLineMessages(@RequestParam Long userId) {
        return chatService.syncOffLineMessages(userId);
    }

    /**
     * 获取聊天室成员列表
     *
     * @param roomId 聊天室ID
     * @return 成员列表(包含在线状态)
     */
    @GetMapping("/room-members")
    @ApiOperation("获取聊天室成员列表")
    public Result getRoomMembers(@RequestParam Long roomId) {
        return chatService.getRoomMembers(roomId);
    }
    /**
     * 向聊天室添加成员
     * @param roomId 聊天室ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    /**
     * 获取单条聊天消息并标记为已读
     * @param roomId 聊天室ID
     * @param messageId 消息ID
     * @return 消息内容
     */
    @GetMapping("/messages/{messageId}")
    @ApiOperation("获取单条聊天消息并标记为已读")
    public Result getChatMessage(@PathVariable Long roomId, @RequestParam Long messageId) {
        return chatService.getChatMessage(roomId, messageId);
    }
    @PostMapping("/add-members")
    @ApiOperation("向聊天室添加成员")
    public Result addRoomMember(@RequestParam Long roomId, @RequestBody List<Long> userIds) {
        return chatService.addRoomMember(roomId, userIds);
    }
    /**
     * 从聊天室移除成员
     * @param userId 要移除的用户ID
     * @param roomId 聊天室ID
     * @return 操作结果
     */
    @DeleteMapping("/remove-member")
    @ApiOperation("从聊天室移除成员")
    public Result removeRoomMember(@RequestParam Long userId, @RequestParam Long roomId) {
        return chatService.removeRoomMember(userId, roomId);
    }
    /**
     * 获取用户在指定聊天室的未读消息数
     * @param userId 用户ID
     * @param roomId 聊天室ID
     * @return 未读消息数
     */
    @GetMapping("/unread-count")
    @ApiOperation("获取用户在指定聊天室的未读消息数")
    public Result getUnreadCountByRoom(@RequestParam Long userId, @RequestParam Long roomId) {
        return chatService.getUnrendCountByRoom(userId, roomId);
    }
    /**
     * 获取用户所有聊天室的未读消息数
     * @param userId 用户ID
     * @return 各聊天室未读消息数(按房间ID分组)
     */
    @GetMapping("/all-unread-counts")
    @ApiOperation("获取用户所有聊天室的未读消息数")
    public Result getAllUnreadCounts(@RequestParam Long userId) {
        return chatService.getAllUnreadCounts(userId);
    }
    /**
     * 清零用户在指定聊天室的未读消息数
     * @param userId 用户ID
     * @param roomId 聊天室ID
     * @return 操作结果
     */
    @DeleteMapping("/clear-unread")
    @ApiOperation("清零用户在指定聊天室的未读消息数")
    public Result clearUnReadCount(@RequestParam Long userId, @RequestParam Long roomId) {
        return chatService.clearUnReadCount(userId, roomId);
    }
    /**
     * 获取聊天室信息
     * @param roomId 聊天室ID
     * @return 聊天室信息
     */
    @GetMapping("/room")
    @ApiOperation("获取聊天室信息")
    public Result getChatRoom(@RequestParam Long roomId) {
        return chatService.getChatRoom(roomId);
    }
    /**
     * 获取用户加入的所有聊天室
     * @param userId 用户ID
     * @return 聊天室列表
     */
    @GetMapping("/user-rooms")
    @ApiOperation("获取用户加入的所有聊天室")
    public Result getUserChatRoom(@RequestParam Long userId) {
        return chatService.getUserChatRoom(userId);
    }
    /**
     * 获取用户在线状态
     * @param userId 用户ID
     * @return 在线状态(0:离线,1:在线,-1:用户不存在)
     */
    @GetMapping("/online-status")
    @ApiOperation("获取用户在线状态")
    public Result getUserOnlineStatus(@RequestParam Long userId) {
        return chatService.getUserOnlineStatus(userId);
    }
}

