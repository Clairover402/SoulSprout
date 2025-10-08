package com.future.domain.vo;

import com.future.allUtils.enums.QuestionType;
import com.future.domain.DTO.OptionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class ANSQuestionVO {
    /**
     *  问题id
     */
    private Long questionId;
    /**
     *  问题类型
     */
    private QuestionType questionType;
    /**
     *  问题排序
     */
    private Integer questionSortOrder;
    /**
     *  问题内容
     */
    private String questionContent;
    /**
     *  选项
     */
    private List<OptionDTO> options;
    /**
     *  答案
     */
    private String answer;
}
