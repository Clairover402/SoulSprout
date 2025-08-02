package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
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
    private double score;
    /**
     *  完成时间
     */
    private LocalDateTime completedAt;
}
