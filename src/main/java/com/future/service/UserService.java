package com.future.service;

import com.future.domain.DTO.PasswordDTO;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;

public interface UserService {
    Result roleCertification(RoleCertificationDTO dto);

    Result getUserInfo();

    Result updatePassword(PasswordDTO dto);
}
