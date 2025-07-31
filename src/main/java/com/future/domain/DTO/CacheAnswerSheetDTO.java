package com.future.domain.DTO;


import com.future.allUtils.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class CacheAnswerSheetDTO {
    /**
     *  创建人姓名
     */
    private String creatorName;
    /**
     *  总得分
     */
    private Long  totalScore;
    /**
     *  问卷id
     */
    private Long questionnaireId;
    /**
     *  完成时间
     */
    private LocalDateTime completeAt;


    public String getCompleteAt() {
        return DateUtil.dateFormat(completeAt);
    }

}
