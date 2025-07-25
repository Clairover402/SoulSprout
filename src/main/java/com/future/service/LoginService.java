package com.future.service;

import com.future.domain.Result;
import com.future.domain.User;

public interface LoginService {
    Result accountLogin(User user);

    Result emailLogin(User user);
}
