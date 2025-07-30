package com.future.controller;


import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.LoginUserDetails;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    @Autowired
    private UserService userService;


    //用户申请高级身份
    @PostMapping("/roleCertification")
    public Result roleCertification(RoleCertificationDTO dto) {
        return userService.roleCertification(dto);
    }

}
