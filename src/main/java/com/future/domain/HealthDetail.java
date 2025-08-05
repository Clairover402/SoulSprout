package com.future.domain;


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
    private Integer userId;
    private String className;
    private Integer averageScore;
    private LocalDateTime completedAt;
}
