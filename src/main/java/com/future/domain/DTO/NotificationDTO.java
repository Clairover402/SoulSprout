package com.future.domain.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO{
    private Long notificationId;
    private Long userId;//点赞/评论/收藏的用户id
    private String userName;
    private String avatar;
    private String content;//通知的内容
    private Long articleId;
    private Long commentId;
    private String title;
    private Long receiverId;
    private Date createdAt;
    private String parentContent;
    private String sonContent;
    private String type;
    private Integer UnreadCount;
}

