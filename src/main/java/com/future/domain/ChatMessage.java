package com.future.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    @ApiModelProperty("消息id")
    private long Id;
    @ApiModelProperty("所属聊天室Id")
    private long chatRoomId;
    @ApiModelProperty("发送者id")
    private long senderId;
    @ApiModelProperty("消息内容")
    private String content;
    @ApiModelProperty("消息类型 文本/图片")
    private String messageType;
    @ApiModelProperty("0未读 1已读")
    private int isRead;
    @ApiModelProperty("发送时间")
    private Date sendTime;
}
