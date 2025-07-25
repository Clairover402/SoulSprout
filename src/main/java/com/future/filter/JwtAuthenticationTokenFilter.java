package com.future.filter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.future.allUtils.utils.JwtUtil;
import com.future.domain.LoginUserDetails;
import com.future.domain.User;
import com.future.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import io.netty.util.internal.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.invoke.LambdaConversionException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter{

    @Autowired
    private StringRedisTemplate redisCache;
    @Autowired
    private UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取token
        String token =request.getHeader("Authorization");
        //token判空
        if(!StringUtils.hasText(token)){
            filterChain.doFilter(request,response);
            return;
        }

        //解析token
        String userIdStr;
        try {
            Claims claims = JwtUtil.parseJWT(token);
            //从token中获取userId
            userIdStr = claims.getSubject();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        int userId=Integer.parseInt(userIdStr);
        // TODO 根据userId从redis中查询用户信息
        //String redisKey = "login:" + userId;
        //LoginUser loginUser = redisCache.getCacheObject(redisKey);

        //没用Redis先查数据库
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getId,userId);
        User user = userMapper.selectOne(queryWrapper);


        //模拟查询权限信息
        List<String> list = new ArrayList<>(Arrays.asList("test"));
        LoginUserDetails loginUser = new LoginUserDetails(user,list);


        //存入SecurityContextHolder
        // TODO redis获取权限信息封装到Authentication中
        UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(loginUser,null,loginUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        //放行
        filterChain.doFilter(request,response);
    }
}
