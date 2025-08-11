package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.DTO.UserDTO;
import com.future.domain.StudentClass;
import com.future.domain.UserClass;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserClassMapper extends BaseMapper<UserClass> {
}
