package com.future.domain.DTO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.future.domain.Question;
import com.future.domain.Questionnaire;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireDTO  {
    @ApiModelProperty("问卷标题")
    private String title;
    @ApiModelProperty("问卷描述")
    private String description;
    @ApiModelProperty("问卷发布状态·0：未发布，1：已发布")
    private Integer publishStatus;
    @ApiModelProperty("问卷中的问题")
    private List<QuestionDTO> questions;
}
