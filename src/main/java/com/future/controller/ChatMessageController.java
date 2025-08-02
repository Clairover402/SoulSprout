package com.future.controller;

import com.future.domain.Result;
import com.future.service.ChatMessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "聊天信息管理")
public class ChatMessageController {
    @Autowired
    private ChatMessageService messageService;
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
            @RequestParam("roomId") Long roomId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return messageService.getHistoryMessages(roomId, pageNum, pageSize);
    }

    /**
     * 用户上线时同步离线消息
     *
     * @return 离线消息列表(按聊天室分组)
     */
    @PostMapping("/sync-offline")
    @ApiOperation("用户上线时同步离线消息")
    public Result syncOffLineMessages() {
        return messageService.syncOffLineMessages();
    }
    /**
     * 获取单条聊天消息并标记为已读
     * @param roomId 聊天室ID
     * @param messageId 消息ID
     * @return 消息内容
     */
    @GetMapping("/messages")
    @ApiOperation("获取单条聊天消息并标记为已读")
    public Result getChatMessage(@RequestParam Long roomId, @RequestParam Long messageId) {
        return messageService.getChatMessage(roomId, messageId);
    }
    /**
     * 获取用户在指定聊天室的未读消息数
     * @param roomId 聊天室ID
     * @return 未读消息数
     */
    @GetMapping("/unread-count")
    @ApiOperation("获取用户在指定聊天室的未读消息数")
    public Result getUnreadCountByRoom( @RequestParam Long roomId) {
        return messageService.getUnrendCountByRoom(roomId);
    }
    /**
     * 获取用户所有聊天室的未读消息数
     * @return 各聊天室未读消息数(按房间ID分组)
     */
    @GetMapping("/all-unread-counts")
    @ApiOperation("获取用户所有聊天室的未读消息数")
    public Result getAllUnreadCounts() {
        return messageService.getAllUnreadCounts();
    }
    /**
     * 清零用户在指定聊天室的未读消息数
     * @param roomId 聊天室ID
     * @return 操作结果
     */
    @DeleteMapping("/clear-unread")
    @ApiOperation("清零用户在指定聊天室的未读消息数")
    public Result clearUnReadCount( @RequestParam Long roomId) {
        return messageService.clearUnReadCount(roomId);
    }

}
