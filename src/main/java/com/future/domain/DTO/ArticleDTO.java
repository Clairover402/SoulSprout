package com.future.domain.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleDTO {
    @ApiModelProperty("文章标题")
    private String title;

    @ApiModelProperty("文章内容")
    private String content;

    @ApiModelProperty("文章分类")
    private Long categoryId;


    @ApiModelProperty("文章标签名称列表")
    private List<String> tagNames;

    @ApiModelProperty("文章图片url")
    private String imageUrl;
}
