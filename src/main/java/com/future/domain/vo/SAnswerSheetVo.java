package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
/**
 *  历史问卷得分类
 */
public class SAnswerSheetVo {
    /**
     * 创建者的名字
     */
    private String creatorName;
    /**
     * 建议
     */
    private String suggestion;
    /**
     * 总分
     */
    private Integer score;
    /**
     *  完成时间
     */
    private LocalDateTime completedAt;
    /**
     * 总分
     */
    private Integer totalScore;
}
