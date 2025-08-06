package com.future.domain.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class QuestionnaireResponseVOForT {
    private Long questionnaireId;
    private String title;
    private String description;
    private Integer totalNum;
    private Integer answeredNum;
    private Integer totalScore;
    private Integer averageScore;
    public Integer getAverageScore(){
        if(answeredNum == 0){
            return 0;
        }else{
            return totalScore / answeredNum;
        }
    }
}
