package com.future.controller;

import com.future.domain.Result;
import com.future.domain.User;
import com.future.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
    @Autowired
    private LoginService loginService;
    @PostMapping("accountLogin")
    public Result accountLogin(@RequestBody User user) {
        return loginService.accountLogin(user);
    }

    @PostMapping("emailLogin")
    public Result emailLogin(@RequestBody User user) {
        return loginService.emailLogin(user);
    }

    @GetMapping("hello")
    public Result hello() {
        return Result.ok("hello");
    }
}
