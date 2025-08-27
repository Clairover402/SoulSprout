package com.future.domain.DTO;

import com.future.domain.StudentClassAuthentication;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudentClassAuthDTO extends StudentClassAuthentication {
    // 用户核心身份信息
    private String username;      // 用户名
    private String account;       // 账号
    private String realName;      // 真实姓名
    private String phone;         // 手机号
}
