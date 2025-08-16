package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentBackEndVO {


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



    private String gender;

    private String bio;

    private Integer isCertified;

    private List<String> roles;
}
