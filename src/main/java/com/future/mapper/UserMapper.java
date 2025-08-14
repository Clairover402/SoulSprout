package com.future.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.User;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User>{

    String getClassName(@Param("user_id") Long userId);


    List<Integer> getUserRole(@Param("user_id") Long userId);


}


