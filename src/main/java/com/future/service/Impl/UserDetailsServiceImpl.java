package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.domain.LoginUserDetails;
import com.future.domain.User;
import com.future.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserMapper userMapper;

    /**
     *
     * 该方法仅在登录时调用一次
     *
     *
     * 由于SecurityConfig配置了@EnableGlobalMethodSecurity(prePostEnabled = true)
     * SpringSecurity会检查Authentication的权限信息，如果为null就403报错
     * 因此返回值LoginUser必须使用携带权限信息的构造函数
     *
     */
    @Override
    public UserDetails loadUserByUsername(String account) throws UsernameNotFoundException {
        //根据账户查询 用户
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        qw.eq(User::getAccount,account);
        User user = userMapper.selectOne(qw);
        //没有查到用户就抛出异常
        if(Objects.isNull(user)){
            throw new RuntimeException();
        }
        // TODO 查询用户的权限信息
        //这里模拟权限信息
        List<String> list = new ArrayList<>(Arrays.asList("test"));

        //把数据封装成UserDetails类型返回
        return new LoginUserDetails(user,list);
    }
}
