package com.future.domain.DTO;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireDTO  {
    /**
     *  问卷标题
     */
    private String title;
    /**
     *  问卷描述
     */
    private String description;
    /**
     * 问卷发布状态·0：未发布，1：已发布
     */
    private Integer publishStatus;
    /**
     *  问题列表
     */
    private List<QuestionDTO> questions;
}
