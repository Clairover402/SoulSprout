package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("category")
public class Category {
    @ApiModelProperty("分类ID")
    private Integer id;
    @ApiModelProperty("分类名称")
    private String name;
}
