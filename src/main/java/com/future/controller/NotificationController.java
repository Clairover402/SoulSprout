package com.future.controller;

import com.future.domain.Result;
import com.future.service.NotificationService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {
    @Autowired
    private NotificationService notificationService;
    @GetMapping("/getLikeNotification")
    @ApiOperation("获取点赞的通知")
    public Result getLikeNotification()
    {
        return notificationService.getLikeNotification();
    }
    @GetMapping("/getCommentNotification")
    @ApiOperation("获取评论的通知")
    public Result getCommentNotification()
    {
        return notificationService.getCommentNotification();
    }
    @GetMapping("/getMarkNotification")
    @ApiOperation("获取收藏的通知")
    public Result getMarkNotification()
    {
        return notificationService.getMarkNotification();
    }

}
