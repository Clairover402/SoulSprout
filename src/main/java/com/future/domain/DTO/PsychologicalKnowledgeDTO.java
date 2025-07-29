package com.future.domain.DTO;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PsychologicalKnowledgeDTO {
    /**
     *  标题
     */
    private String title;
    /**
     * 知识库类型
     */
    private String knowledgeType;
    /**
     *  内容
     */
    private String content;

}
