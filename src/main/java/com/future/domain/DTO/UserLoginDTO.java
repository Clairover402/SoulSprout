package com.future.domain.DTO;

import lombok.Data;

@Data
public class UserLoginDTO {
    private String account;  //用户账号
    private String password; //密码
    private String email;  //邮箱
    private String captcha;   //验证码
    private String role;    //身份
}