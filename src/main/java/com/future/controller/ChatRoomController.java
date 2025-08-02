package com.future.controller;

import com.future.domain.Result;
import com.future.service.ChatRoomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
@Api(tags = "聊天室管理")
@RestController
public class ChatRoomController {
    @Autowired
    private ChatRoomService roomService;
    /**
     * 创建私聊
     * @param userId 要私聊对象的id
     * @return
     */
    @PostMapping("/insertPrivateChat")
    Result insertChatRoom(@RequestParam("userId") Long userId) {
        return roomService.getOrCreatePrivateChatRoom(userId);
    }
    /**
     * 老师创建群聊
     * @return
     */
    @PostMapping("/creatChatRoom")
    Result creatChatRoom( @RequestParam("classId") Long classId) {
        return roomService.creatChatRoom( classId);
    }
    /**
     * 获取用户加入的所有聊天室
     * @return 聊天室列表
     */
    @GetMapping("/user-rooms")
    @ApiOperation("获取用户加入的所有聊天室")
    public Result getUserChatRoom() {
        return roomService.getUserChatRoom();
    }
    /**
     * 获取聊天室信息
     * @param roomId 聊天室ID
     * @return 聊天室信息
     */
    @GetMapping("/room")
    @ApiOperation("获取聊天室信息")
    public Result getChatRoom(@RequestParam Long roomId) {
        return roomService.getChatRoom(roomId);
    }
    /**
     * 获取医生列表，用于选择医生进行心理咨询
     */
    @GetMapping("/DoctorList")
    public Result getDoctorList()
    {
        return roomService.DoctorsList();
    }
    /**
     * 创建或获取心理咨询室
     */
    @PostMapping("/creatCounselingroom")
    public Result creatCounselingroom(@RequestParam Long userId)
    {
        return roomService.creatCounselingroom(userId);
    }
}
