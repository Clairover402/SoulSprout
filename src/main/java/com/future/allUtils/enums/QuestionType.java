package com.future.allUtils.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public enum QuestionType {
    SINGE(1, "单选"),
    MULTIPLE(2, "多选");
    @EnumValue // 数据库存储的值
    private final Integer value;
    private final String description;

}
