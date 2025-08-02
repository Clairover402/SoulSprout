package com.future.domain.vo;



import com.future.allUtils.utils.DateUtil;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnswerSheetVO {
    /**
     * 学生姓名
     */
    private String realName;
    /**
     * 班级
     */
    private String className;
    /*
    *  答卷id
    * */
    private Long answerSheetId;
    /**
     * 总得分
     */
    private Integer totalScore;
    /**
     * 建议
     */
    private String suggestion;
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
}
