package com.future.service.Impl;

import com.future.allUtils.utils.JwtUtil;
import com.future.domain.LoginUserDetails;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;

/**
 * 登录服务实现类
 * @author huayue
 *
 * 1.AuthenticationManager.authenticate(...)进行认证
 * 参数类型是Authentication,因此创建了其实现类对象UsernamePasswordAuthenticationToken
 * 返回值是authentication，封装了认证信息
 * 2.authenticate为空则登录失败
 *           不为空-->其内含有LoginUserDetails对象，封装了用户信息
 * 3.获取用户信息存入redis
 * 4.生成token返回给前端
 * 登陆成功
 */


@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Override
    public Result accountLogin(User user) {
        //创建UsernamePasswordAuthenticationToken(是Authentication的一个实现类)
        //作为下面authenticate方法的参数（Authentication类型）
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        user.getAccount(),
                        user.getPassword(),
                        Collections.emptyList()
                );
        //认证
        Authentication authenticate =
                authenticationManager.authenticate(authenticationToken);
        //没查询到用户
        if(Objects.isNull(authenticate)){
            return Result.fail("登录失败,用户名或密码错误");
        }
        //查询到用户了
        //根据用户id生成token并传给前端，后续请求携带token
        //断点调试可以看到principal的具体内容
        LoginUserDetails principal =
                (LoginUserDetails)authenticate.getPrincipal();

        Long id = principal.getUser().getId();
        String jwt = JwtUtil.createJWT(String.valueOf(id), JwtUtil.JWT_TTL);//一个小时过期

        //TODO 将完整用户信息存入redis

        //token传给前端
        HashMap<String,String> map = new HashMap<>();
        map.put("token",jwt);
        return Result.ok(map);
        //至此完成登录
    }
}
