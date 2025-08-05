package com.future.domain;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class QuestionnaireResponse {
    private Long id;
    private Long questionnaireId;
    private Integer totalNum;
    private Integer averageScore;
    private Integer answeredNum;
}
