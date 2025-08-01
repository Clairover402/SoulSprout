package com.future.service;

import com.future.domain.Comment;
import com.future.domain.Result;
import com.github.pagehelper.PageInfo;


public interface CommentService {
    Result addComment(Comment comment);


    Result deleteComment(Long commentId);

    public Result getCommentsByArticle(Long articleId, int pageNum, int pageSize) ;

    public Result getChildComments(Long parentId, int pageNum, int pageSize);

}