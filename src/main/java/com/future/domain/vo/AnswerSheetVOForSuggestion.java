package com.future.domain.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class AnswerSheetVOForSuggestion {

    /**
     * 问卷id
     */
    private Long questionnaireId;
    /**
     *  问卷标题
     */
    private String title;
    /**
     *  问卷总分
     */
    private int totalScore;
    /**
     *  得分
     */
    private int correctScore;
    /**
     *  建议
     */
    private String suggestion;
    /**
     * 描述
     */
    private String description;
    /**
     *  问卷详情
     */
    private List<ANSQuestionVO> answerDetails;

}
