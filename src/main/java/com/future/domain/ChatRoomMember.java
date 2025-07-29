package com.future.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoomMember {
    @ApiModelProperty("成员id")
private Long Id;
    @ApiModelProperty("聊天室Id")
private Long chatRoomId;
    @ApiModelProperty("用户id,关联user表")
private Long userId;
    @ApiModelProperty("在线状态，0离线，1在线")
private int isOnline;
    @ApiModelProperty("加入时间")
private Date joinedAt;
}
