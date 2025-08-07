package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.Result;
import com.future.domain.User;

public interface AdminService extends IService<User> {

    /**
     * 教师获取班级学生列表
     * @param classId 班级ID
     * @return 学生列表
     */
    Result getClassStudents(Long classId);
    Result updateClassStudentStatus(Long studentId, Integer status);

    /**
     * 管理员获取所有用户分页列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页用户列表
     */
    Result getAllUsers(Integer pageNum, Integer pageSize);


    Result updateUserStatus(Long userId, Integer status);
    Long getClassIdByUserId(Long userId);

    /**
     * 管理员审核用户认证
     * @param certificationId 认证ID
     * @param status 审核状态（0：拒绝，1：通过）
     * @param rejectReason 拒绝原因（可选）
     * @return 操作结果
     */
    Result auditCertification(Long certificationId, Integer status, String rejectReason);
    /**
     * 审核学生加入班级申请
     * @param applyId 申请记录ID
     * @param status 审核状态：1-通过，2-拒绝
     * @param rejectReason 拒绝原因（状态为拒绝时必填）
     * @return 操作结果
     */
    Result auditStudentClassApply(Long applyId, Integer status, String rejectReason);
}
