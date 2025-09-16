package com.future.service;

import com.future.domain.DTO.PasswordDTO;
import com.future.domain.DTO.UserLoginDTO;
import com.future.domain.Result;
import com.future.domain.User;

public interface LoginService {
    Result accountLogin(UserLoginDTO user);

    Result emailLogin(UserLoginDTO user);

    Result logout();

    Result forgetPassword(PasswordDTO user);
}
