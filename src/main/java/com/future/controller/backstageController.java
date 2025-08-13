package com.future.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.constants.PermissionConstants;
import com.future.domain.Announcement;
import com.future.domain.Article;
import com.future.domain.Result;
import com.future.domain.Role;
import com.future.service.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/backstage")
public class backstageController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private UserService userService;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private IRoleService roleService;
    @Autowired
    private IPermissionService permissionService;
    @Autowired
    private AnnouncementService announcementService;
    @Autowired
    private TagService tagService;


    /**
     * 审核文章接口
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.TEACHER_ARTICLE_REVIEW + "', '" + PermissionConstants.ADMIN_ARTICLE_REVIEW + "')")
    @PostMapping("/audit/{articleId}")
    public Result auditArticle(@PathVariable Long articleId, @RequestParam Integer isApproved) {
        return articleService.auditArticle(articleId, isApproved);
    }

    /**
     * 获取已审核文章列表（分页）
     */
    @GetMapping("/approved")
    public Result getApprovedArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Article> page = new Page<>(pageNum, pageSize);
        return articleService.getApprovedArticles(page);
    }
    /**
     * 根据分类名字获取已审核文章列表（分页）
     */
    @GetMapping("/category")
    public Result getArticlesByCategoryName(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String categoryName) {
        IPage<Article> page = new Page<>(pageNum, pageSize);
        return articleService.getArticlesByCategoryName(page, categoryName);
    }
    /**
     * 根据标题获取已审核文章列表（分页）
     */

    @GetMapping("/title")
    public Result getArticlesByTitle(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String title) {
        IPage<Article> page = new Page<>(pageNum, pageSize);
        return articleService.getArticlesByTitle(page, title);
    }
    /**
     * 根据分类ID获取已审核文章列表（分页）
     */
    @GetMapping("/category/{categoryId}")
    public Result getArticlesByCategoryId(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @PathVariable Long categoryId) {
        IPage<Article> page = new Page<>(pageNum, pageSize);
        return articleService.getArticlesByCategoryId(page, categoryId);
    }
    /**
     * 根据作者ID获取文章详情
     */
    @GetMapping("/{authorId}")
    public Result getArticleByAuthorId( @RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @PathVariable Long authorId){
        return articleService.getArticleByAuthorId(authorId, pageNum, pageSize);
    }
    /**
     * 获取本人文章详情
     */
    @GetMapping("/self")
    public Result getSelfArticle( @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize){
        return articleService.getSelfArticle(pageNum, pageSize);
    }
    /**
     * 删除本人文章
     */
    @DeleteMapping("/self/{articleId}")
    public Result deleteSelfArticle(@PathVariable Long articleId) {
        return articleService.deleteSelfArticle(articleId);
    }
    /**
     * 管理员删除文章
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.ADMIN_ARTICLE_REVIEW + "')")
    @DeleteMapping("/admin/{articleId}")
    public Result deleteArticle(@PathVariable Long articleId) {
        return articleService.deleteArticle(articleId);
    }
    /**
     * 获取文章点赞接口
     */
    @PostMapping("/like/{articleId}")
    public Result likeArticle(@PathVariable Long articleId) {
        return articleService.getArticleLikeCount(articleId);
    }
    /**
     * 教师查询班级学生信息
     * 只能查询/管理自己班级的学生
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.TEACHER_STUDENT_MANAGE + "','" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @GetMapping("/class/{classId}")
    public Result getClassStudents(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @PathVariable Long classId) {
        return adminService.getClassStudents(pageNum, pageSize, classId);
    }

    /**
     * 教师更新班级学生状态
     * 只能更新自己班级的学生状态
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @PutMapping("/class/student/{studentId}/status")
    public Result updateClassStudentStatus(@PathVariable Long studentId, @RequestParam Integer status) {
        // 实现更新班级学生状态逻辑
        return adminService.updateClassStudentStatus(studentId, status);
    }

    /**
     * 超级管理员管理所有用户信息
     * 可查询/修改/禁用所有用户
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @GetMapping("/all")
    public Result getAllUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 实现获取所有用户列表（分页）逻辑
        return adminService.getAllUsers(pageNum, pageSize);
    }

    @PreAuthorize("hasAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @PutMapping("/{userId}/status")
    public Result updateUserStatus(@PathVariable Long userId, @RequestParam Integer status) {
        // 实现修改用户状态（启用/禁用）逻辑
        return adminService.updateUserStatus(userId, status);
    }
    /**
     * 管理员审核用户认证
     * @param certificationId 认证ID
     * @param status 审核状态（0：拒绝，1：通过）
     * @param rejectReason 拒绝原因（可选）
     * @return 操作结果
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @PostMapping("/certifications/{certificationId}/audit")
    public Result auditCertification(
            @PathVariable Long certificationId,
            @RequestParam Integer status,
            @RequestParam(required = false) String rejectReason) {
        return adminService.auditCertification(certificationId, status, rejectReason);
    }
    /**
     * 管理员查询待审核认证申请列表
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @GetMapping("/certifications/pending")
    @ApiOperation("查询待审核认证申请")
    public Result getPendingCertifications(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return adminService.getPendingCertifications(pageNum, pageSize);
    }
    /**
     * 审核学生加入班级申请
     * @param applyId 申请记录ID
     * @param status 审核状态：0-拒绝 ，1-通过
     * @param rejectReason 拒绝原因（状态为拒绝时必填）
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "', '" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @PostMapping("/class/apply/audit")
    public Result auditStudentJoinClassApply(Long applyId, Integer status, String rejectReason) {
        return adminService.auditStudentJoinClassApply(applyId, status, rejectReason);
    }
    /**
     * 审核学生退出班级申请
     * @param applyId 申请记录ID
     * @param status 审核状态：0-拒绝 ，1-通过
     * @param rejectReason 拒绝原因（状态为拒绝时必填）
     * @return 操作结果
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "', '" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @PostMapping("/class/apply/quit/audit")
    public Result auditStudentQuitClassApply(Long applyId, Integer status, String rejectReason) {
        return adminService.auditStudentQuitClassApply(applyId, status, rejectReason);
    }
    /**
     * 查询待审核班级申请列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 待审核加入班级申请列表
     */
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "', '" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @GetMapping("/class/apply/pending")
    @ApiOperation("查询待审核班级申请")
    public Result getPendingStudentClassApplications(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return adminService.getPendingStudentClassApplications(pageNum, pageSize);
    }
    /**
     * 查询所有公告
     * @return 公告列表
     */
    @PostMapping("/get")
    public Result getAnnouncements(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Announcement> page = new Page<>(pageNum, pageSize);
        return announcementService.getAnnouncements(page);
    }
    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告
     */
    @PostMapping("/getById")
    public Result getAnnouncementById(Long id) {
        return announcementService.getAnnouncementById(id);
    }
    /**
     * 根据名称查询公告
     * @param name 公告名称
     * @return 公告
     */
    @PostMapping("/getByName")
    public Result getAnnouncementsByName(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String name) {
        IPage<Announcement> page = new Page<>(pageNum, pageSize);
        return announcementService.getAnnouncementsByName(page, name);
    }
    /**
     * 根据名称查询标签ID
     * @param name 标签名称
     * @return 标签ID
     */
    @RequestMapping("/select")
    public Long selectTagIdByName(String name) {
        return tagService.selectTagIdByName(name);
    }
    /**
     * 根据名称查询标签ID列表
     * @param tagNames 标签名称列表
     * @return 标签ID列表
     */
    @RequestMapping("/selectIds")
    public List<Long> selectTagIdsByNames(@RequestParam List<String> tagNames) {
        return tagService.selectTagIdsByNames(tagNames);
    }
    /**
     * 查询所有标签
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 标签列表
     */
    @GetMapping("/selectByPage")
    public Result selectByPage(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return tagService.selectByPage(pageNum, pageSize);
    }
    /**
     * 根据用户 ID 查询该用户的角色列表
     * @param userId 用户 ID
     * @return 角色列表
     */
    @GetMapping("/user/{userId}/roles")
    @PreAuthorize("hasAnyAuthority('超级管理员','教师','心理医生')")
    public Result getUserRolesByUserId(@PathVariable Long userId) {
        List<Role> roles = roleService.selectUserRolesByUserId(userId);
        return Result.ok(roles);
    }
}
