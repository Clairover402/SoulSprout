package com.future.service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.Article;
import com.future.domain.DTO.ArticleDTO;
import com.future.domain.Result;

public interface ArticleService extends IService<Article> {

    Result auditArticle(Long articleId, Integer isApproved);
    Result publishArticle( ArticleDTO articleDTO);
    Result getApprovedArticles(IPage<Article> page);
    Result getArticlesByCategory(IPage<Article> page, Long categoryId);
    Result getArticlesByTitle(IPage<Article> page, String title);
}
