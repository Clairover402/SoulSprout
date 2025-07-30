package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.Result;
import com.future.domain.Role;
import com.future.domain.User;
import com.future.mapper.RoleMapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.allUtils.enums.RoleEnum;
import com.future.allUtils.utils.RegexPatterns;

import com.future.domain.Certification;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.mapper.CertificationMapper;

import com.future.mapper.UserMapper;
import com.future.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private CertificationMapper certificationMapper;
    @Autowired
    private UserMapper userMapper;

    //用户申请成为老师、心理医生
    public Result roleCertification(RoleCertificationDTO dto) {

        //1.表单详细身份填写
        User user = SecurityUtils.getCurrentUser().getUser();
        if(user==null){
            return Result.fail("请重新登录");
        }

        //2.校验
        if(!dto.getIdCard().matches(RegexPatterns.ID_CARD_REGEX)){
            return Result.fail("身份证号格式有误");
        }
        if(!dto.getPhone().matches(RegexPatterns.PHONE_REGEX)){
            return Result.fail("手机号格式有误");
        }

        RoleEnum role = RoleEnum.getByRoleName(dto.getRole());
        if (role==null){
            return Result.fail("请选择正确的身份");
        }

        Certification certification = new Certification();
        certification.setUserId(user.getId());
        certification.setRole(dto.getRole());
        certification.setRealName(dto.getRealName());
        certification.setIdCard(dto.getIdCard());
        certification.setPhone(dto.getPhone());
        certification.setAddress(dto.getAddress());

        LambdaQueryWrapper<Certification> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Certification::getUserId,user.getId());
        lqw.eq(Certification::getRole,dto.getRole());
        if(certificationMapper.selectOne(lqw)!=null){
            return Result.fail("请勿重复申请");
        }
        try {
            //2.数据库插入申请信息
            certificationMapper.insert(certification);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }


        return Result.ok();
    }
    /**
     * 教师获取班级学生列表（仅能查看自己任教的班级）
     */
    @Override
    public Result getClassStudents(Long classId) {
        // 1. 获取当前登录教师ID
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 2. 验证该班级是否属于当前教师任教
        Long classIdByUserId = getClassIdByUserId(currentUserId);
        if (!classIdByUserId.equals(classId)) {
            return Result.fail( "无权访问其他班级学生信息");
        }

        // 3. 查询班级学生
        try {
            return Result.ok(baseMapper.getClassStudents(classId));
        } catch (Exception e) {
            log.error("查询班级学生失败", e);
            return Result.fail("查询学生信息失败");
        }
    }

    /**
     * 教师更新本班学生状态（仅能管理自己班级的学生）
     * @param studentId 学生ID
     * @param status 状态值（0：禁用，1：正常）
     */
    public Result updateClassStudentStatus(Long studentId, Integer status) {
        // 1. 校验状态合法性（与updateUserStatus保持一致）
        if (status != 0 && status != 1) {
            return Result.fail("状态值必须为0（禁用）或1（正常）");
        }

        // 2. 校验学生ID非空
        if (studentId == null) {
            return Result.fail("学生ID不能为空");
        }

        // 3. 校验学生存在性
        User student = baseMapper.selectById(studentId);
        if (ObjectUtils.isEmpty(student)) {
            return Result.fail("学生不存在");
        }

        // 4. 校验当前用户是否为教师角色
        Long currentTeacherId = SecurityUtils.getCurrentUserId();
        List<Role> userRoles = roleMapper.selectUserRolesByUserId(currentTeacherId);  // 查询当前用户角色
        boolean isTeacher = userRoles.stream()
                .anyMatch(role -> "teacher".equals(role.getRoleName()));  // 假设教师角色名称为"teacher"（根据实际调整）
        if (!isTeacher) {
            return Result.fail("无权限操作，仅教师可管理学生");
        }

        // 5. 获取当前教师的班级ID（确保教师已分配班级）
        Long teacherClassId = getClassIdByUserId(currentTeacherId);
        if (teacherClassId == null) {
            return Result.fail("当前教师未分配班级，请联系管理员");
        }

        // 6. 获取学生的班级ID（确保学生属于某个班级）
        Long studentClassId = baseMapper.getClassIdByUserId(studentId);  // 复用查询用户班级的方法
        if (studentClassId == null) {
            return Result.fail("该学生未分配班级");
        }

        // 7. 校验学生是否属于当前教师的班级（核心权限控制）
        if (!teacherClassId.equals(studentClassId)) {
            return Result.fail("无权管理其他班级的学生");
        }

        // 8. 更新学生状态（参考updateUserStatus的更新逻辑）
        try {
            User updateStudent = new User();
            updateStudent.setId(studentId);
            updateStudent.setStatus(status);
            baseMapper.updateById(updateStudent);
            return Result.ok("学生状态更新成功");
        } catch (Exception e) {
            return Result.fail("更新学生状态失败，请重试");
        }
    }
    /**
     * 超级管理员获取所有用户（分页）
     */
    @Override
    public Result getAllUsers(Integer pageNum, Integer pageSize) {
        try {
            Page<User> page = new Page<>(pageNum, pageSize);
            Page<User> userPage = baseMapper.selectPage(page, new QueryWrapper<>());
            return Result.ok(userPage);
        } catch (Exception e) {
            log.error("查询所有用户失败", e);
            return Result.fail("查询用户列表失败");
        }
    }

    /**
     * 超级管理员更新用户状态
     */
    public Result updateUserStatus(Long userId, Integer status) {
        // 1. 校验状态合法性
        if (status != 0 && status != 1) {
            return Result.fail("状态值必须为0（禁用）或1（正常）");
        }

        // 2. 校验用户存在性
        User user = baseMapper.selectById(userId);
        if (ObjectUtils.isEmpty(user)) {
            return Result.fail("用户不存在");
        }

        // 3. 禁止禁用超级管理员自身
        Long currentAdminId = SecurityUtils.getCurrentUserId();
        if (userId.equals(currentAdminId) && status == 0) {
            return Result.fail("不能禁用当前登录的管理员账户");
        }

        // 4. 更新状态
        try {
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setStatus(status);
            baseMapper.updateById(updateUser);
            return Result.ok("状态更新成功");
        } catch (Exception e) {
            log.error("更新用户状态失败", e);
            return Result.fail("更新用户状态失败");
        }
    }

    @Override
    public Long getClassIdByUserId(Long userId) {
        return baseMapper.getClassIdByUserId(userId);
    }



}
