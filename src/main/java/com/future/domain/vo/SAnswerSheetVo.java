package com.future.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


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
    /**
     * 建议
     */
    private String suggestion;
    private String getCompletedAt() {
        return completedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
