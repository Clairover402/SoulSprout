package com.future.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.Article;
import com.future.domain.Comment;
import com.future.domain.Result;
import com.future.domain.DTO.PageDTO;
import com.future.domain.vo.CommentVO;
import com.future.mapper.ArticleMapper;
import com.future.mapper.CommentMapper;
import com.future.mapper.NotificationMapper;
import com.future.service.CommentService;
import com.future.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
        // 检查评论内容内容是否为空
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

        // 设置创建时间和评论者id
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUserId(SecurityUtils.getCurrentUserId());
        int result = commentMapper.insert(comment);
        /*
        if(result>0)
        {
            if(comment.getParentId()!=0)
            {
                Comment comment1 = commentMapper.selectById(comment.getParentId());
                notificationService.sendComment(comment1.getUserId(),comment.getId(),"回复了你的评论");
            }else{
                Article article = articleMapper.selectById(comment.getArticleId());
                notificationService.sendComment(article.getAuthorId(),comment.getId(),"评论了你的文章");
            }
        }*/
        return result > 0 ? Result.ok("评论添加成功") : Result.fail("评论添加失败");
    }

    @Override
    public Result getCommentsByArticle(Long articleId, int pageNum, int pageSize) {
        // 参数校验
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 10;
        if (articleId == null) {
            return Result.fail("文章ID不能为空");
        }

        // 1. 创建MyBatis-Plus分页对象
        Page<CommentVO> page = new Page<>(pageNum, pageSize);

        // 2. 调用Mapper层方法（自动分页）
        Page<CommentVO> commentPage = commentMapper.getCommentsByArticle(page, articleId);

        // 3. 获取所有评论构建树形结构
        List<CommentVO> allComments = commentPage.getRecords();
        List<CommentVO> fullTree = buildCommentTree(allComments);

        // 4. 提取一级评论（parentId=0）
        List<CommentVO> firstLevelComments = fullTree.stream()
                .filter(vo -> vo.getParentId() == 0L)
                .collect(Collectors.toList());

        // 5. 转换为自定义PageDTO
        PageDTO<CommentVO> pageDTO = new PageDTO<CommentVO>()
                .setRows(firstLevelComments)
                .setTotal(commentPage.getTotal())
                .setTotalPage(commentPage.getPages());

        return Result.ok(pageDTO);
    }

    @Override
    public Result getChildComments(Long parentId, int pageNum, int pageSize) {
        // 参数校验
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 5;
        if (parentId == null) {
            return Result.fail("父评论ID不能为空");
        }

        // 1. 创建分页对象
        Page<CommentVO> page = new Page<>(pageNum, pageSize);

        // 2. 调用mapper方法自动分页
        Page<CommentVO> childPage = commentMapper.getChildComments(page, parentId);

        // 3. 转换为PageDTO返回
        return Result.ok(PageDTO.pageConvert(childPage));
    }

    @Override
    @Transactional
    public Result deleteComment(Long commentId) {
        deleteCommentAndChildren(commentId);
        return Result.ok("评论删除成功");
    }

    private void deleteCommentAndChildren(Long commentId) {
        // 查询子评论
        List<Comment> childComments = commentMapper.selectChildComments(commentId);
        for (Comment child : childComments) {
            deleteCommentAndChildren(child.getId());
        }
        commentMapper.deleteById(commentId);
    }

    // 基于CommentVO构建评论树
    private List<CommentVO> buildCommentTree(List<CommentVO> allComments) {
        // 按父ID分组
        Map<Long, List<CommentVO>> commentMap = allComments.stream()
                .collect(Collectors.groupingBy(CommentVO::getParentId));

        // 构建顶级评论（parentId=0）并递归添加子评论
        return commentMap.getOrDefault(0L, Collections.emptyList()).stream()
                .map(topVo -> {
                    buildChildren(topVo, commentMap); // 递归填充子评论
                    return topVo;
                })
                .collect(Collectors.toList());
    }

    // 递归为父评论添加子评论
    private void buildChildren(CommentVO parentVo, Map<Long, List<CommentVO>> commentMap) {
        Long parentId = parentVo.getId();
        List<CommentVO> children = commentMap.getOrDefault(parentId, Collections.emptyList());

        if (!children.isEmpty()) {
            parentVo.setChildren(children); // 直接设置子评论列表
            // 递归处理子评论的子评论
            children.forEach(childVo -> buildChildren(childVo, commentMap));
        }
    }
}
