package com.future.domain.vo;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationType {
    Like("点赞"),
    Comment("评论"),
    Mark("收藏"),
    Question("问卷系统");
    private final String description;
}
