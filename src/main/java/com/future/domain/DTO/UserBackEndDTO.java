package com.future.domain.DTO;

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
public class UserBackEndDTO {

    private Long id;
    private String authorIdStr;
    private String account;
    private String username;

    private String email;
    private String realName;
    private String address;
    private String idCard;
    private String phone;
    private String avatar;
    /**
     * 账号状态（0禁言/1正常/3禁用）
     */
    private Integer status;

    private String gender;
    private String bio;
    private Integer isCertified;
}