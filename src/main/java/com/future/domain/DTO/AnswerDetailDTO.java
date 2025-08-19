package com.future.domain.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnswerDetailDTO {
    /**
     *  问题id
     */
    private String questionId;
    /**
     *  选项 （A,B,C,D）
     */
    private String sortOrder;

}
