package com.future.controller;

import com.future.domain.DTO.StudentClassDTO;
import com.future.domain.Result;
import com.future.service.AdminService;
import com.future.allUtils.constants.PermissionConstants;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 教师查询班级学生信息
     * 只能查询/管理自己班级的学生
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @GetMapping("/class/{classId}")
    public Result getClassStudents(@PathVariable Long classId) {
        // 实现获取班级学生列表逻辑
        return adminService.getClassStudents(classId);
    }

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

    @ApiOperation(value = "创建班级")
    @PostMapping("/contributeClass")
    public Result contributeClass (StudentClassDTO dto){
            return adminService.contributeClass(dto);
    }

}