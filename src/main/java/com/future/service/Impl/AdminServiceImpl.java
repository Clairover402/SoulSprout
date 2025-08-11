package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.enums.RoleEnum;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.StudentClassDTO;
import com.future.mapper.*;
import com.future.service.AdminService;
import com.future.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, User> implements AdminService {
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private CertificationMapper certificationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private StudentClassMapper studentClassMapper;
    @Autowired
    private UserClassMapper userClassMapper;
    @Autowired
    private StudentClassAuthenticationMapper studentClassAuthenticationMapper;
    @Autowired
    private ChatRoomService chatRoomService;
    @Autowired
    private ChatRoomMapper chatRoomMapper;
    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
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
     * @param status 状态值（0：禁言，1：正常）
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
            return Result.fail("状态值必须为0（禁言）或1（正常）");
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

    /**
     * 审核用户角色认证申请
     * @param certificationId 认证记录ID
     * @param status 审核状态：1-通过，2-拒绝
     * @param rejectReason 拒绝原因（状态为拒绝时必填）
     */
    @Override
    @Transactional
    public Result auditCertification(Long certificationId, Integer status, String rejectReason) {
        // 1. 校验审核状态参数合法性
        if (status == null || (status != 0 && status != 1)) {
            return Result.fail("审核状态无效，必须是0（拒绝）或1（通过）");
        }

        // 2. 拒绝时必须提供原因
        if (status == 0 && (rejectReason == null || rejectReason.trim().isEmpty())) {
            return Result.fail("拒绝审核时必须提供拒绝原因");
        }

        // 3. 查询认证记录是否存在
        Certification certification = certificationMapper.selectById(certificationId);
        if (certification == null) {
            return Result.fail("认证申请不存在或已被删除");
        }

        // 4. 检查是否处于待审核状态
        if (!"待审核".equals(certification.getStatus())) {
            return Result.fail("该申请已审核，无法重复操作");
        }

        // 5. 更新认证记录状态
        certification.setStatus(status == 0 ? "已拒绝" : "已通过");
        certification.setRejectReason(status == 0 ? rejectReason.trim() : "");
        int updateRows = certificationMapper.updateById(certification);

        if (updateRows > 0) {
            // 6. 审核通过时同步更新用户信息
            if (status == 1) {
                User user = userMapper.selectById(certification.getUserId());
                if (user == null) {
                    throw new RuntimeException("关联用户不存在，审核失败");
                }

                // 将角色名称转换为角色ID（需与RoleEnum匹配）
                RoleEnum roleEnum = RoleEnum.getByRoleName(certification.getRole());
                if (roleEnum == null) {
                    throw new RuntimeException("角色信息异常，审核失败");
                }

                user.setRole(roleEnum.getRoleId());
                user.setIsCertified(1); // 标记为已认证
                user.setUpdatedAt(LocalDateTime.now());
                userMapper.updateById(user);
//                // 7. 同步更新用户角色（支持新增/更新）
//                LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
//                queryWrapper.eq(UserRole::getUserId, user.getId());
//                UserRole existingUserRole = userRoleMapper.selectOne(queryWrapper);
//
//                if (existingUserRole != null) {
//                    // 若已存在角色记录，则更新角色ID和更新时间
//                    existingUserRole.setRoleId(roleEnum.getRoleId());
//                    existingUserRole.setCreatedAt(LocalDateTime.now());
//                    userRoleMapper.updateById(existingUserRole);
//                } else {
//                    // 若不存在角色记录，则新增
//                    UserRole userRole = new UserRole();
//                    userRole.setUserId(user.getId());
//                    userRole.setRoleId(roleEnum.getRoleId());
//                    userRole.setCreatedAt(LocalDateTime.now());
//                    userRoleMapper.insert(userRole);
//                }
//
//                  8. 仅插入新的用户角色记录
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleEnum.getRoleId());
                userRole.setCreatedAt(LocalDateTime.now());
                userRoleMapper.insert(userRole);

            }
            return Result.ok("审核成功");
        } else {
            return Result.fail("审核失败，请重试");
        }
    }
    @Override
    public Result getPendingCertifications(Integer pageNum, Integer pageSize) {
        try {
            Page<Certification> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<Certification> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Certification::getStatus, "待审核")
                    .orderByDesc(Certification::getAppliedAt);

            Page<Certification> certificationPage = certificationMapper.selectPage(page, queryWrapper);
            return Result.ok(certificationPage);
        } catch (Exception e) {
            return Result.fail("查询认证申请失败");
        }
    }

    @Override
    public Result getPendingStudentClassApplications(Integer pageNum, Integer pageSize) {
        try {
            // 创建分页对象
            Page<StudentClassAuthentication> page = new Page<>(pageNum, pageSize);

            // 构建查询条件：状态为"待审核"，按申请时间降序排序
            LambdaQueryWrapper<StudentClassAuthentication> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(StudentClassAuthentication::getStatus, "待审核")
                    .orderByDesc(StudentClassAuthentication::getAppliedAt);  // 假设存在 appliedAt 字段记录申请时间

            // 执行分页查询
            Page<StudentClassAuthentication> applicationPage = studentClassAuthenticationMapper.selectPage(page, queryWrapper);

            return Result.ok(applicationPage);
        } catch (Exception e) {
            log.error("查询班级申请失败", e);  // 建议添加日志记录异常
            return Result.fail("查询班级申请失败");
        }
    }

    @Override
    @Transactional
    public Result auditStudentJoinClassApply(Long applyId, Integer status, String rejectReason) {
        // 1. 校验审核状态参数合法性
        if (status == null || (status != 0 && status != 1)) {
            return Result.fail("审核状态无效，必须是0（拒绝）或1（通过）");
        }

        // 2. 拒绝时必须提供原因
        if (status == 0 && (rejectReason == null || rejectReason.trim().isEmpty())) {
            return Result.fail("拒绝申请时必须提供拒绝原因");
        }

        // 3. 查询申请记录是否存在且为"加入班级"类型
        StudentClassAuthentication apply = studentClassAuthenticationMapper.selectById(applyId);
        if (apply == null) {
            return Result.fail("加入班级申请不存在或已被删除");
        }
        if (!"加入".equals(apply.getApplyType())) {
            return Result.fail("该申请非加入班级类型，无法审核");
        }

        // 4. 检查是否处于待审核状态
        if (!"待审核".equals(apply.getStatus())) {
            return Result.fail("该申请已审核，无法重复操作");
        }

        // 5. 获取当前审核人ID和角色（复用现有权限逻辑）
        Long reviewerId = SecurityUtils.getCurrentUserId();
        List<Role> reviewerRoles = roleMapper.selectUserRolesByUserId(reviewerId);
        boolean isAdmin = reviewerRoles.stream().anyMatch(role -> "超级管理员".equals(role.getRoleName()));
        boolean isTeacher = reviewerRoles.stream().anyMatch(role -> "教师".equals(role.getRoleName()));

        if (!isAdmin && !isTeacher) {
            return Result.fail("无权限审核班级申请，仅管理员和教师可操作");
        }

        // 6. 教师只能审核自己班级的申请
        if (isTeacher) {
            Long teacherClassId = getClassIdByUserId(reviewerId);
            if (!teacherClassId.equals(apply.getClassId())) {
                return Result.fail("无权审核其他班级的申请");
            }
        }

        // 7. 更新申请记录状态
        apply.setStatus(status == 1 ? "已通过" : "已拒绝");
        apply.setRejectReason(status == 0 ? rejectReason.trim() : null);
        apply.setReviewerId(reviewerId);
        apply.setReviewedAt(LocalDateTime.now());
        int updateRows = studentClassAuthenticationMapper.updateById(apply);

        if (updateRows > 0) {
            // 8. 审核通过时添加学生到班级（加入班级的核心逻辑）
            if (status == 1) {
                Long studentId = apply.getStudentId();
                Long existingClassId = getClassIdByUserId(studentId); // 复用查询用户班级的方法
                if (existingClassId != null) {
                    return Result.fail("该学生已加入其他班级，无法重复加入");
                }
                // 检查是否已在班级中
                LambdaQueryWrapper<UserClass> userClassWrapper = new LambdaQueryWrapper<>();
                userClassWrapper.eq(UserClass::getUserId, apply.getStudentId())
                        .eq(UserClass::getClassId, apply.getClassId());

                if (userClassMapper.selectCount(userClassWrapper) > 0) {
                    return Result.fail("该学生已在班级中，无需重复添加");
                }

                // 添加到班级
                UserClass userClass = new UserClass();
                userClass.setUserId(apply.getStudentId());
                userClass.setClassId(apply.getClassId());
                userClass.setJoinedAt(LocalDateTime.now());
                userClassMapper.insert(userClass);

                Long classId = apply.getClassId();
                LambdaQueryWrapper<ChatRoom> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ChatRoom::getClassId, classId);
            }
            return Result.ok("审核成功");
        } else {
            return Result.fail("审核失败，请重试");
        }
    }

    @Override
    @Transactional
    public Result auditStudentQuitClassApply(Long applyId, Integer status, String rejectReason) {
        // 1. 校验审核状态参数合法性（复用加入班级的校验逻辑）
        if (status == null || (status != 0 && status != 1)) {
            return Result.fail("审核状态无效，必须是0（拒绝）或1（通过）");
        }

        // 2. 拒绝时必须提供原因
        if (status == 0 && (rejectReason == null || rejectReason.trim().isEmpty())) {
            return Result.fail("拒绝申请时必须提供拒绝原因");
        }

        // 3. 查询申请记录是否存在且为"退出班级"类型
        StudentClassAuthentication apply = studentClassAuthenticationMapper.selectById(applyId);
        if (apply == null) {
            return Result.fail("退出班级申请不存在或已被删除");
        }
        if (!"退出".equals(apply.getApplyType())) {
            return Result.fail("该申请非退出班级类型，无法审核");
        }

        // 4. 检查是否处于待审核状态（复用现有逻辑）
        if (!"待审核".equals(apply.getStatus())) {
            return Result.fail("该申请已审核，无法重复操作");
        }

        // 5. 权限校验（与加入班级共用同一套权限逻辑）
        Long reviewerId = SecurityUtils.getCurrentUserId();
        List<Role> reviewerRoles = roleMapper.selectUserRolesByUserId(reviewerId);
        boolean isAdmin = reviewerRoles.stream().anyMatch(role -> "超级管理员".equals(role.getRoleName()));
        boolean isTeacher = reviewerRoles.stream().anyMatch(role -> "教师".equals(role.getRoleName()));

        if (!isAdmin && !isTeacher) {
            return Result.fail("无权限审核班级申请，仅管理员和教师可操作");
        }

        // 6. 教师只能审核自己班级的申请
        if (isTeacher) {
            Long teacherClassId = getClassIdByUserId(reviewerId);
            if (!teacherClassId.equals(apply.getClassId())) {
                return Result.fail("无权审核其他班级的申请");
            }
        }

        // 7. 更新申请记录状态
        apply.setStatus(status == 1 ? "已通过" : "已拒绝");
        apply.setRejectReason(status == 0 ? rejectReason.trim() : null);
        apply.setReviewerId(reviewerId);
        apply.setReviewedAt(LocalDateTime.now());
        int updateRows = studentClassAuthenticationMapper.updateById(apply);

        if (updateRows > 0) {
            // 8. 审核通过时从班级中移除学生（退出班级的核心逻辑）
            if (status == 1) {
                // 从用户班级关联表中删除记录
                LambdaQueryWrapper<UserClass> userClassWrapper = new LambdaQueryWrapper<>();
                userClassWrapper.eq(UserClass::getUserId, apply.getStudentId())
                        .eq(UserClass::getClassId, apply.getClassId());

                userClassMapper.delete(userClassWrapper);

            }
            return Result.ok("审核成功");
        } else {
            return Result.fail("审核失败，请重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result contributeClass(StudentClassDTO dto) {
        // 校验参数是否为空
        if (dto.getStudentClassName() == null ||dto.getGrade() == null) {
            return Result.fail("参数不能为空");
        }

        // 截取className的前两个字符
        String firstTwoChars = dto.getStudentClassName().substring(0, 2);
        // 比较截取的结果与grade是否相同
        if (!firstTwoChars.equals(dto.getGrade())){
            return Result.fail("班级与年级不匹配");
        }

        //查询班级是否存在
        LambdaQueryWrapper<StudentClass> lqw = new LambdaQueryWrapper<>();
        lqw.eq(StudentClass::getClassName,dto.getStudentClassName());
        StudentClass studentClass = studentClassMapper.selectOne(lqw);
        if (studentClass != null){
            return Result.fail("班级已存在");
        }

        //添加班级
        StudentClass studentClass1 = new StudentClass();
        studentClass1.setClassName(dto.getStudentClassName());
        studentClass1.setGrade(dto.getGrade());
        studentClass1.setTeacherId(SecurityUtils.getCurrentUserId());
        studentClass1.setCreatedAt(LocalDateTime.now());
        studentClass1.setUpdatedAt(LocalDateTime.now());
        studentClassMapper.insert(studentClass1);

        //创建班级群聊
        Long classId = studentClass1.getId();
        Result result = chatRoomService.creatChatRoom(classId);
        return Result.ok(result);
    }


}