package com.future.controller;

import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.service.UserService;
import com.future.allUtils.constants.PermissionConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    //用户申请高级身份
    @PostMapping("/roleCertification")
    public Result roleCertification(RoleCertificationDTO dto) {
        return userService.roleCertification(dto);
    }
    /**
     * 教师查询班级学生信息
     * 只能查询/管理自己班级的学生
     */
    @PreAuthorize("hasAuthority('" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @GetMapping("/class/{classId}")
    public Result getClassStudents(@PathVariable Long classId) {
        // 实现获取班级学生列表逻辑
        return userService.getClassStudents(classId);
    }

    @PreAuthorize("hasAuthority('" + PermissionConstants.TEACHER_STUDENT_MANAGE + "')")
    @PutMapping("/class/student/{studentId}/status")
    public Result updateClassStudentStatus(@PathVariable Long studentId, @RequestParam Integer status) {
        // 实现更新班级学生状态逻辑
        return userService.updateClassStudentStatus(studentId, status);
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
        return userService.getAllUsers(pageNum, pageSize);
    }

    @PreAuthorize("hasAuthority('" + PermissionConstants.ADMIN_USER_MANAGE + "')")
    @PutMapping("/{userId}/status")
    public Result updateUserStatus(@PathVariable Long userId, @RequestParam Integer status) {
        // 实现修改用户状态（启用/禁用）逻辑
        return userService.updateUserStatus(userId, status);
    }
}

