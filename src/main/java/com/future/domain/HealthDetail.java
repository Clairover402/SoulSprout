package com.future.domain;


import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class HealthDetail {
    private Long id;
    private String realName;
    private Long userId;
    private String className;
    private Integer score;
    private LocalDateTime completedAt;
    private String avatar;
    private int totalSize;
    @TableField(exist = false)
    private double averageScore;

    public double getAverageScore() {
        return totalSize > 0 ? (double)score/totalSize : 0;
    }
}
