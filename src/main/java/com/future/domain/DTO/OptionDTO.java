package com.future.domain.DTO;


import com.future.allUtils.enums.OptionOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OptionDTO {

    /**
     * 选项排序
     */
    private OptionOrder sortOrder;
    /**
     * 选项内容
     */
    private String content;
    /**
     *  选项分数
     */
    private Integer score;
}
