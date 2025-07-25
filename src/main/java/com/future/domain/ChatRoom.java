package com.future.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoom {
    @ApiModelProperty("聊天室Id")
    private long Id;
    @ApiModelProperty("聊天室名字")
    private String roomName;
    @ApiModelProperty("类型(0=班级，1=私聊，2=咨询）")
    private String roomType;
    @ApiModelProperty("关联班级id,班级类型时非空")
    private long classId;
    @ApiModelProperty("创建者id,关联user表")
    private long createdBy;
    @ApiModelProperty("创建时间")
    private Date createdAt;
}
