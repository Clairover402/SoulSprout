package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.Comment;
import com.future.domain.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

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


    //乐观锁更新点赞数
    @Update("update comment set like_count =#{newCount} , updated_at = NOW()\n" +
            "            where id=#{commentId} and like_count=#{oldCount}")
    int updateLikeCount(@Param("commentId") Long commentId,
                        @Param("oldCount") Long oldCount,
                        @Param("newCount")  Long newCount);
}