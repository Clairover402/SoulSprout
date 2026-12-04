package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.socket.WebSocketMessage;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO{
    private Long userId;//点赞/评论/收藏的用户id
    private String userName;
    private String avatar;
    private String content;//通知的内容
    private Long articleId;
    private Long commentId;
    private String title;
    private String type;
    private Long receiverId;
    private Date createdAt;
    private Long notificationId;
    private String commentContent;
}
