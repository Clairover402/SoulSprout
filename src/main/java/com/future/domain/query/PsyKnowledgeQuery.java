package com.future.domain.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class PsyKnowledgeQuery extends PageQuery {
    @ApiModelProperty("知识库类型")
    private String knowledgeType;
    @ApiModelProperty("知识库名称")
    private String title;
    @ApiModelProperty("知识库内容")
    private String content;
    @ApiModelProperty("知识库作者")
    private Long authorId;
    @ApiModelProperty("知识库状态")
    private Integer status;
    @ApiModelProperty("知识库创建时间")
    private LocalDateTime startTime;
    @ApiModelProperty("知识库更新时间")
    private LocalDateTime endTime;
}
