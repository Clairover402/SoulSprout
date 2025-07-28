package com.future.controller;

import com.future.domain.DTO.UserLoginDTO;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.service.RegisterService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegisterController {
    @Autowired
    private RegisterService registerService;
    @PostMapping("sendCode")
    public Result sendCode(String email){
        return registerService.sendCaptcha(email);
    }
    @PostMapping("register")
    public Result register(@RequestBody UserLoginDTO user,
                           @RequestParam String captcha){
        return registerService.register(user,captcha);
    }
}
