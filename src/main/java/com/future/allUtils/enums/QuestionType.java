package com.future.allUtils.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;

import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
public enum QuestionType {
    SINGE( "单选"),
    MULTIPLE("多选");

    @EnumValue  // 序列化时的值
    private final String description;

}
