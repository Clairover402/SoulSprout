package com.future.service;

import com.future.domain.DTO.LikeDTO;
import com.future.domain.DTO.CollectionDTO;
import com.future.domain.DTO.PasswordDTO;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.Result;

public interface UserService {
    Result roleCertification(RoleCertificationDTO dto);

    Result getUserInfo();

    Result updatePassword(PasswordDTO dto);

    public Result like(LikeDTO dto);

    public Result cancelLike(LikeDTO dto);

    Result getUserLikeList(LikeDTO dto, Integer pageNum, Integer pageSize);

    // 收藏相关方法
    Result collection(CollectionDTO dto);
    Result cancelCollection(CollectionDTO dto);
    Result getUserCollectionList(CollectionDTO dto, Integer pageNum, Integer pageSize);
}
