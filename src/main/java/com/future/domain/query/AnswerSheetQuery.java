package com.future.domain.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnswerSheetQuery extends PageQuery {
    /**
     * 年级
     */
    private String grade;
    /**
     * 班级名称
     */
    private String className;
    /**
     * 学生姓名
     */
    private String studentName;
    /**
     *  问卷标题
     */
    private String title;
    /**
     *  分数区间
     */
    private Integer startScore;
    private Integer endScore;
    /**
     * 完成时间区间
     */
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
