package com.future.controller;

import com.future.domain.Result;
import com.future.service.ChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
@RestController
@Api(tags = "通信功能")
public class ChatController {
    @Autowired
    private ChatService chatService;
    @PostMapping("/insertPrivateChat")
    Result insertChatRoom(@RequestParam("userId") Long userId )
    {
        return chatService.getOrCreatePrivateChatRoom(userId);
    }

    /**
     * 老师创建群聊
     * @return
     */
    @PostMapping("/creatChatRoom")
    Result creatChatRoom(@RequestParam("userId")Long userId,@RequestParam("classId")Long classId)
    {
        return chatService.creatChatRoom(userId,classId);
    }
}
