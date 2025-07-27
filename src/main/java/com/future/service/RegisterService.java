package com.future.service;

import com.future.domain.Result;
import com.future.domain.User;

public interface RegisterService {
    Result register(User user, String captcha);

    Result sendCaptcha(String email);
}
