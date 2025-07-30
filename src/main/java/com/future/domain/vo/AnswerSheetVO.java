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
     * 用户名
     */
    private String username;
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
    public String getCompletedAt() {
        return DateUtil.dateFormat(completedAt);
    }


}
