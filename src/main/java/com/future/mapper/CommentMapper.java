package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.Comment;
import com.future.domain.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    // 获取文章评论树（一级评论）
    Page<CommentVO> getCommentsByArticle
            (Page<CommentVO> page, @Param("articleId") Long articleId);
    // 子评论查询方法
    Page<CommentVO> getChildComments(
            Page<CommentVO> page,
            @Param("parentId") Long parentId

    );

    // 新增查询子评论ID的方法（用于删除操作）
    List<Comment> selectChildComments(@Param("parentId") Long parentId);

}