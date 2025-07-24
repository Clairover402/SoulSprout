package com.future.filter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper; // 使用 Jackson 的 ObjectMapper
import com.future.allUtils.utils.JwtUtil;
import com.future.domain.LoginUserDetails;
import com.future.domain.User;
import com.future.mapper.UserMapper;
import io.jsonwebtoken.Claims;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ---Jwt认证过滤器
 *  @author huayue
 * 1.获取token
 * 2.解析token获取其中的userId
 * 3.从redis中获取用户信息
 * 4.存入SecurityContextHolder中
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 使用 Jackson 的 ObjectMapper
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //1.获取token
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        //2.解析token
        String userIdStr;
        try {
            Claims claims = JwtUtil.parseJWT(token);
            userIdStr = claims.getSubject();
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

//        //3.从redis中获取信息
//        String userJson = stringRedisTemplate.opsForValue().get("login:token:" + userIdStr);
//        if (userJson == null || !StringUtils.hasText(userJson)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//        //4.反序列化为 LoginUserDetails 对象
//        LoginUserDetails loginUserDetails = mapper.readValue(userJson, LoginUserDetails.class);

        //现在还没用Redis，先查数据库
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getId,String.valueOf(userIdStr));
        User user = userMapper.selectOne(queryWrapper);

        // TODO redis获取权限信息封装到Authentication中
        //模拟查询权限信息
        List<String> list = new ArrayList<>(Arrays.asList("test"));
        LoginUserDetails loginUser = new LoginUserDetails(user,list);

        //5.构建认证对象并存入 SecurityContextHolder
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(loginUser,null,loginUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        //放行
        filterChain.doFilter(request,response);

        //6.继续执行后续过滤器
        filterChain.doFilter(request, response);
    }
}
