package com.future.domain.DTO;


import com.future.allUtils.enums.QuestionType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionDTO {


    /**
     *  问题排序
     */
    private Integer sortOrder;
    /**
     * 问题内容
     */
    private String content;

    /**
     *  类型
     */
    private QuestionType questionType;
    /**
     *  选项列表
     */
    private List<OptionDTO> options;
}
