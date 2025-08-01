package com.future.service;

import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;

public interface UserService {
    Result roleCertification(RoleCertificationDTO dto);

    Result getUserInfo();

    Result updatePassword(String email,String captcha,String newPassword);
}
