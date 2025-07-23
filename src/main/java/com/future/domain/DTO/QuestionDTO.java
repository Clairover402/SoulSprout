package com.future.domain.DTO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.future.allUtils.enums.QuestionType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("问题DTO")
public class QuestionDTO {
    @ApiModelProperty("问题内容")
    private String content;
    @ApiModelProperty("排序")
    private Integer sortOrder;
    @ApiModelProperty("问题类型")
    private QuestionType questionType;
    @ApiModelProperty("选项列表")
    private List<OptionDTO> options;
}
