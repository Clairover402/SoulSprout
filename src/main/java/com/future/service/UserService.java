package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;
import com.future.domain.Role;
import com.future.domain.User;

import java.util.List;

public interface UserService extends IService<User> {
    Result roleCertification(RoleCertificationDTO dto);

    /**
     * 教师获取班级学生列表
     *
     * @param classId 班级ID
     * @return 学生列表
     */
    Result getClassStudents(Long classId);

    Result updateClassStudentStatus(Long studentId, Integer status);

    /**
     * 管理员获取所有用户分页列表
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页用户列表
     */
    Result getAllUsers(Integer pageNum, Integer pageSize);


    Result updateUserStatus(Long userId, Integer status);

    Long getClassIdByUserId(Long userId);

}