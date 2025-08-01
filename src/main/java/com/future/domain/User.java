package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户表实体类
 * 对应数据库表：user
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user")
public class User {


    /**
     * 用户唯一标识
     */
    private Long id;

    /**
     * 登录账号
     */
    private String account;

    /**
     * 用户别名
     */
    private String username;

    /**
     * 加密存储的密码（bcrypt加密）
     */
    private String password;

    /**
     * 注册邮箱
     */
    private String email;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 地址
     */
    private String address;

    /**
     * 身份证号（18位）
     */
    private String idCard;

    /**
     * 联系方式（手机号）
     */
    private String phone;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 账号状态（0禁用/1正常）
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 角色
     * 1.学生
     * 2.教师
     * 3.心理医生
     * 4.超级管理员
     */
    private Integer role;

    private String gender;

    private String bio;

    private Integer isCertified;
}