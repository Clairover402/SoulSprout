package com.future.service;

import com.future.domain.Result;
import com.github.pagehelper.PageInfo;
import com.future.domain.DTO.CommentDTO;


public interface CommentService {
    Result addComment(CommentDTO commentDTO);

    Result deleteComment(Long commentId);

    Result getCommentsByArticle(Long articleId, int pageNum, int pageSize);

    Result getChildComments(Long parentId, int pageNum, int pageSize);

    Result getCommentsByTarget(Long targetId, Integer targetType, int pageNum, int pageSize);

}