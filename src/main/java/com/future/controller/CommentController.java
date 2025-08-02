package com.future.controller;

import com.future.domain.Comment;
import com.future.domain.Result;
import com.future.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comment")
@Api(tags = "评论管理")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    @ApiOperation("添加评论")
    public Result addComment(@RequestBody Comment comment) {
        return commentService.addComment(comment);
    }

    @GetMapping("/list")
    @ApiOperation("获取文章评论树（一级评论）")
    public Result getCommentsByArticle(
            @RequestParam Long articleId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return commentService.getCommentsByArticle(articleId, pageNum, pageSize);
    }

    @GetMapping("/children")
    @ApiOperation("获取子评论")
    public Result getChildComments(
            @RequestParam Long parentId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "5") int pageSize
    ) {
        return commentService.getChildComments(parentId, pageNum, pageSize);
    }

    @DeleteMapping("/{commentId}")
    @ApiOperation("删除评论及其子评论")
    public Result deleteComment(@PathVariable Long commentId) {
        return commentService.deleteComment(commentId);
    }
}