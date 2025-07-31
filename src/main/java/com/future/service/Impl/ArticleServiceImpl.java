package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.Article;
import com.future.domain.DTO.ArticleDTO;
import com.future.domain.Result;
import com.future.domain.Role;
import com.future.mapper.ArticleMapper;
import com.future.mapper.RoleMapper;
import com.future.service.ArticleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Override
    public Result publishArticle(ArticleDTO articleDTO) {
        // 1. 检查用户登录状态
        try {
            SecurityUtils.getCurrentUser();
        } catch (RuntimeException e) {
            return Result.fail("请先登录");
        }

        // 2. 手动校验参数（保持不变）
        if (StringUtils.isEmpty(articleDTO.getTitle()) || articleDTO.getTitle().length() > 100) {
            return Result.fail("标题不能为空且不超过100字");
        }
        if (StringUtils.isEmpty(articleDTO.getContent()) || articleDTO.getContent().length() > 5000) {
            return Result.fail("内容不能为空且不超过5000字");
        }
        if (articleDTO.getCategoryId() == null) {
            return Result.fail("文章分类ID不能为空");
        }

        // 3. 转换为实体类并补全字段
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);

// 4. 设置时间字段（修正字段名）
        article.setCreatedAt(LocalDateTime.now());  // 修正：createdAt
        article.setUpdatedAt(LocalDateTime.now());  // 修正：updatedAt

        Long authorId = SecurityUtils.getCurrentUserId();  // 获取当前用户ID
        article.setAuthorId(authorId);  // 补充作者ID

        List<Role> userRoles = roleMapper.selectUserRolesByUserId(authorId);
        if (userRoles == null || userRoles.isEmpty()) {
            return Result.fail("用户角色不存在");
        }

        String authorRole = userRoles.get(0).getRoleName();
        article.setAuthorRole(authorRole);
        article.setViews(0);          // views 初始为0
        article.setIsApproved(0);     // 未审核状态（Integer类型）

// 6. 保存文章（异常捕获）
        try {
            articleMapper.insert(article);
            return Result.ok("提交成功待审核");
        } catch (Exception e) {
            log.error("文章保存失败", e);  // 打印详细错误日志
            return Result.fail("服务器内部错误");
        }
    }



    /**
     * 文章审核接口实现
     * 更新文章的审核状态（isApproved），并记录审核时间和审核人
     */
    @Override
    public Result auditArticle(Long articleId, Integer isApproved) {
        // 1. 校验审核状态参数合法性
        if (isApproved == null || (isApproved != 0 && isApproved != 1)) {
            return Result.fail("审核状态无效，必须是0（未通过）或1（通过）");
        }

        // 2. 查询文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            return Result.fail("文章不存在或已被删除");
        }

        // 3. 更新审核状态和时间（类型完全匹配）
        article.setIsApproved(isApproved);
        article.setUpdatedAt(LocalDateTime.now());


        // 4. 保存更新
        int updateRows = articleMapper.updateById(article);

        return updateRows > 0 ? Result.ok("审核成功") : Result.fail("审核失败，请重试");
    }
@Override
    public Result getApprovedArticles(IPage<Article> page) {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        // 明确使用Integer类型的1表示审核通过（与数据库字段类型一致）
        queryWrapper.eq(Article::getIsApproved, 1)
                .orderByDesc(Article::getCreatedAt); // 按创建时间倒序

        // 执行分页查询
        IPage<Article> resultPage = articleMapper.selectPage(page, queryWrapper);

        // 返回分页数据（包含总条数、当前页数据等）
        return Result.ok(resultPage);
    }

    @Override
    public Result getArticlesByCategory(IPage<Article> page, Long categoryId) {
        // 校验分类ID是否有效
        if (categoryId == null || categoryId <= 0) {
            return Result.fail("分类ID无效，请提供有效的分类ID");
        }

        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        // 查询指定分类下已审核通过的文章
        queryWrapper.eq(Article::getCategoryId, categoryId)
                .eq(Article::getIsApproved, 1)  // 只查询审核通过的
                .orderByDesc(Article::getCreatedAt);  // 按创建时间倒序

        // 执行分页查询
        IPage<Article> resultPage = articleMapper.selectPage(page, queryWrapper);

        // 返回分页数据
        return Result.ok(resultPage);
    }

    @Override
    public Result getArticlesByTitle(IPage<Article> page, String title) {
        // 校验标题参数
        if (StringUtils.isEmpty(title)) {
            return Result.fail("标题不能为空，请输入查询关键词");
        }

        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        // 模糊查询标题（包含关键词），且只查询已审核通过的文章
        queryWrapper.like(StringUtils.isNotBlank(title), Article::getTitle, title)
                .eq(Article::getIsApproved, 1)  // 只查询审核通过的
                .orderByDesc(Article::getCreatedAt);  // 按创建时间倒序

        // 执行分页查询
        IPage<Article> resultPage = articleMapper.selectPage(page, queryWrapper);

        // 返回分页数据
        return Result.ok(resultPage);
    }

}