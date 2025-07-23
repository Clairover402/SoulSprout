package com.future.allUtils.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public enum QuestionType {
    SINGE( "单选"),
    MULTIPLE("多选");

    @EnumValue  // 序列化时的值
    private final String description;

}
