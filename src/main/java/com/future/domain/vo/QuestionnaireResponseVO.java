package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireResponseVO {
    private String creatorName;
    private Integer averageScore;
    private LocalDateTime startAt;
    private Integer totalNum;
    private Integer answeredNum;
}
