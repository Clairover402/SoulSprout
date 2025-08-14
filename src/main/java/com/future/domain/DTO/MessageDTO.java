package com.future.domain.DTO;

import lombok.Data;

import java.util.Date;

@Data
public class MessageDTO {
    /**
     * 消息ID（作为游标）
     */
    private String id;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 发送时间
     */
    private Date sendTime;

    /**
     * 发送者ID
     */
    private String senderId;

    /**
     * 发送者昵称
     */
    private String senderName;

    /**
     * 发送者头像
     */
    private String senderAvatar;
    /**
     * 所属聊天室ID
     */
    private String chatRoomId;
    /**
     * 消息类型（可选，1=文本，2=图片等）
     */
    private Integer messageType;
    /**
     * 判断是否是本人发送的消息
     */
    private Boolean isMine;
}
