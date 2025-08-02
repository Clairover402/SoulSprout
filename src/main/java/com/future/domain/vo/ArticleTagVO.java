package com.future.domain.vo;

import com.future.domain.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleTagVO {
    private Long articleId;  // 文章ID
    private Long tagId;      // 标签ID

}