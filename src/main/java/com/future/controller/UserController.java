package com.future.controller;


import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;
import com.future.service.UserService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("getUserInfo")
    @ApiOperation("前端获取当前用户信息")
    public Result getUserInfo() {
        return userService.getUserInfo();
    }



    @ApiOperation("用户角色认证")
    @PostMapping("/roleCertification")
    public Result roleCertification(RoleCertificationDTO dto) {
        return userService.roleCertification(dto);
    }

    @ApiOperation("用户修改密码")
    @PostMapping("/updatePassword")
    public Result updatePassword(String email,String captcha,String newPassword) {
        return userService.updatePassword(email,captcha,newPassword);
    }
}
