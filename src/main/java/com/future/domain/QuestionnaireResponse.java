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
public class QuestionnaireResponse {
    private Long id;
    private Long questionnaireId;
    private Integer totalNum;
    private Integer answeredNum;
    private String creatorName;
    private Integer score;
    private LocalDateTime startAt;
    @TableField(exist = false)
    private double averageScore;
}
