package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    // 获取文章的所有评论
    List<Comment> getCommentsByArticleId(@Param("articleId") Long articleId);

    // 获取某评论的所有子评论
    List<Comment> getChildComments(@Param("parentId") Long parentId);
}