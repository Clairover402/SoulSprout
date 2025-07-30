package com.future.domain;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.future.allUtils.enums.QuestionType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("questionnaire")
public class Questionnaire {
    @TableId(type = IdType.AUTO)
    private Long id;
    @ApiModelProperty("问卷标题")
    private String title;
    @ApiModelProperty("问卷描述")
    private String description;
    @ApiModelProperty("问卷创建者id")
    private Long creatorId;
    @ApiModelProperty("创建者角色")
    private String creatorRole;
    @ApiModelProperty("问卷发布状态·0：未发布，1：已发布")
    @TableField("is_published")
    private Integer publishStatus;
    @ApiModelProperty("问卷创建时间")
    @TableField("created_at")
    private LocalDateTime createdTime;
    @ApiModelProperty("问卷更新时间")
    @TableField("updated_at")
    private LocalDateTime updatedTime;
    private LocalDateTime expiredTime;
}
