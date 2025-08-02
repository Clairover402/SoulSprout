package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.Article;
import com.future.domain.Comment;
import com.future.domain.vo.CommentTreeVo;
import com.future.domain.Result;
import com.future.mapper.ArticleMapper;
import com.future.mapper.CommentMapper;
import com.future.mapper.NotificationMapper;
import com.future.service.ArticleService;
import com.future.service.CommentService;
import com.future.service.NotificationService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private ArticleMapper articleMapper;
    @Override
    public Result addComment(Comment comment) {
        // 检查评论内容是否为空
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            return Result.fail("评论内容不能为空");
        }

        // 检查父评论是否存在（如果parentId不为0）
        if (comment.getParentId() != 0) {
            Comment parentComment = commentMapper.selectById(comment.getParentId());
            if (parentComment == null) {
                return Result.fail("父评论不存在");
            }
        }

        // 设置创建时间
        comment.setCreatedAt(LocalDateTime.now());
        //设置评论者id
        comment.setUserId(SecurityUtils.getCurrentUserId());
        int result = commentMapper.insert(comment);
        if (result > 0) {
            Article article = articleMapper.selectById(comment.getArticleId());
            Long receiverId=article.getAuthorId();
            notificationService.sendComment(receiverId,comment.getArticleId(),comment.getContent());
            return Result.ok("评论添加成功");
        } else {
            return Result.fail("评论添加失败");
        }
    }

    @Override
    public Result getCommentsByArticle(Long articleId, int pageNum, int pageSize) {
        // 参数校验
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 10;

        // 1. 查询文章所有评论
        LambdaQueryWrapper<Comment> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Comment::getArticleId, articleId)
                .orderByAsc(Comment::getCreatedAt);
        List<Comment> allComments = commentMapper.selectList(lqw);

        if (allComments.isEmpty()) {
            return Result.ok(new PageInfo<>(Collections.emptyList()));
        }

        // 2. 构建完整评论树
        List<CommentTreeVo> fullTree = buildCommentTree(allComments);

        // 3. 提取一级评论（parentId=0）
        List<CommentTreeVo> firstLevelComments = fullTree.stream()
                .filter(vo -> vo.getParentId() == 0L)
                .collect(Collectors.toList());

        // 4. 手动分页
        int total = firstLevelComments.size();
        int fromIndex = (pageNum - 1) * pageSize;
        if (fromIndex >= total) {
            return Result.ok(new PageInfo<>(Collections.emptyList()));
        }

        int toIndex = Math.min(fromIndex + pageSize, total);
        List<CommentTreeVo> pageList = firstLevelComments.subList(fromIndex, toIndex);

        // 5. 构造分页信息
        PageInfo<CommentTreeVo> pageInfo = new PageInfo<>(pageList);
        pageInfo.setTotal(total);
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        pageInfo.setPages((total + pageSize - 1) / pageSize);

        return Result.ok(pageInfo);
    }

    @Override
    public Result getChildComments(Long parentId, int pageNum, int pageSize) {
        // 参数校验
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 5;

        PageHelper.startPage(pageNum, pageSize);
        List<Comment> children = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getParentId, parentId)
                        .orderByAsc(Comment::getCreatedAt)
        );

        return Result.ok(new PageInfo<>(children));
    }

    @Override
    @Transactional
    public Result deleteComment(Long commentId) {
        deleteCommentAndChildren(commentId);
        return Result.ok("评论删除成功");
    }

    // 递归删除评论及其子评论
    private void deleteCommentAndChildren(Long commentId) {
        // 查询该子评论的所有子评论并删除
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getParentId, commentId);
        List<Comment> childComments = commentMapper.selectList(queryWrapper);

        // 递归删除子评论
        for (Comment child : childComments) {
            deleteCommentAndChildren(child.getId());
        }

        // 删除当前评论
        commentMapper.deleteById(commentId);
    }

    // 评论树构建方法
    private List<CommentTreeVo> buildCommentTree(List<Comment> allComments) {
        // 按父ID分组
        Map<Long, List<Comment>> commentMap = allComments.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));

        // 创建顶级评论列表（parentId=0）
        List<CommentTreeVo> commentVo = commentMap.getOrDefault(0L, Collections.emptyList()).stream()
                .map(topComment -> {
                    CommentTreeVo vo = convertToVo(topComment);
                    buildChildren(vo, commentMap); // 递归构建子树
                    return vo;
                })
                .collect(Collectors.toList());

            return commentVo;
    }

    // 递归构建子评论
    private void buildChildren(CommentTreeVo parentVo, Map<Long, List<Comment>> commentMap) {
        Long parentId = parentVo.getId();
        List<Comment> children = commentMap.getOrDefault(parentId, Collections.emptyList());
        if (!children.isEmpty()) {
            List<CommentTreeVo> childVos = children.stream()
                    .map(this::convertToVo)
                    .collect(Collectors.toList());

            parentVo.setChildren(childVos);
            // 递归处理子节点
            childVos.forEach(vo -> buildChildren(vo, commentMap));
        }
    }

    // 实体转视图对象
    private CommentTreeVo convertToVo(Comment comment) {
        CommentTreeVo vo = new CommentTreeVo();
        vo.setId(comment.getId());
        vo.setArticleId(comment.getArticleId());
        vo.setUserId(comment.getUserId());
        vo.setContent(comment.getContent());
        vo.setParentId(comment.getParentId());
        vo.setCreatedAt(comment.getCreatedAt());
        vo.setChildren(new ArrayList<>()); // 初始化子列表
        return vo;
    }
}