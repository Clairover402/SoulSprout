package com.future.domain.vo;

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
public class HealthDetailVO {
    private Long userId;
    private String realName;
    private String className;
    private int averageScore;
    private LocalDateTime completedAt;
    public String getCompletedAt() {
        return DateUtil.dateFormat(completedAt);
    }
}
