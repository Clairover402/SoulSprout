package com.future.domain.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;


@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class AnswerSheetQuery extends PageQuery {
    /**
     *  学生id
     */
    private Long userId;
    /**
     * 班级名称
     */
    private String className;
    /**
     * 学生姓名
     */
    private String studentName;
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
