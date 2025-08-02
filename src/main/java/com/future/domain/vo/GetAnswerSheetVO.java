package com.future.domain.vo;

import com.future.domain.DTO.AnswerDetailDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class GetAnswerSheetVO extends AnswerSheetVO {
    /*
    * 回答详情
    * */
    private List<AnswerDetailDTO> answerList;
}
