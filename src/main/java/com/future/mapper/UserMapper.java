package com.future.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper extends BaseMapper<User>{

    String getClassName(@Param("user_id") Long userId);

}


