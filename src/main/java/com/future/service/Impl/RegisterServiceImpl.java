package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.domain.DTO.UserLoginDTO;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.mapper.UserMapper;
import com.future.service.RegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import  com.future.allUtils.utils.CacheClient;
import org.springframework.util.StringUtils;

import static com.future.allUtils.constants.RedisCacheConstants.REGISTER_CAPTCHA_PREFIX;
import static com.future.allUtils.utils.RegexPatterns.*;

/**
 * @Description:注册方法
 * @Author: huayue
 *
 *
 * 1. 参数校验
 * 2. 校验账号是否已存在
 *    校验邮箱是否已存在
 * 3. 校验验证码
 * 4. 密码加密处理 (使用BCrypt加密)
 * 5. 设置默认值
 * 6. 保存用户信息 (MyBatis-Plus的save方法)
 * 7. 注册成功
 */

@Service
public class RegisterServiceImpl implements RegisterService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Autowired
    private EmailServiceImpl emailService;
    @Autowired
    private CacheClient CacheClient;
    @Autowired
    private StringRedisTemplate StringRedisTemplate;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result register(UserLoginDTO user, String captchaCode) {
        if(!user.getEmail().matches(EMAIL_REGEX)){
            return Result.fail("邮箱格式有误");
        }
        if(!user.getPassword().matches(PASSWORD_REGEX)){
            return Result.fail("密码格式有误,应为8-20位字母、数字、" +
                    "特殊字符，至少包含大小写字母、数字、特殊字符中的两种");
        }


        // 2. 校验邮箱是否已存在
        LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
        emailWrapper.eq(User::getEmail, user.getEmail());
        if(userMapper.selectCount(emailWrapper)>0){
            return Result.fail("邮箱已被注册，请更换邮箱");
        }

        // 3. 校验验证码
        String captcha = StringRedisTemplate.opsForValue().get(REGISTER_CAPTCHA_PREFIX + user.getEmail());
        if(!StringUtils.hasText(captcha)){
            return Result.fail("验证码已过期");
        }
        if(!captcha.equals(captchaCode)){
            return Result.fail("验证码错误");
        }

        //设置默认值
        User u=new User();
        u.setEmail(user.getEmail());
        u.setAvatar("https://avatars.githubusercontent.com/u/10251080?s=200&v=4");

        //3.Bcrypt密码加密
        u.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        userMapper.insert(u);

        return  Result.ok();
    }

    @Override
    public Result sendCaptcha(String email) {
        //校验上一次发送的验证码是否未过期
        String captchaKey = REGISTER_CAPTCHA_PREFIX + email;
        String hasCaptcha = stringRedisTemplate.opsForValue().get(captchaKey);
        Long expireSeconds = stringRedisTemplate.getExpire(captchaKey, TimeUnit.SECONDS);
        // 检查 Redis 中是否存在未过期的验证码
        if (StringUtils.hasText(hasCaptcha)) {
            // 存在则说明上一次发送的验证码未过期
            return Result
            .fail("上一次发送的验证码未过期，请"+expireSeconds+"秒后再尝试");
        }


        // 生成验证码
        Random random = new Random();
        int codeNum = random.nextInt(9000) + 1000;

        //验证码存入redis
        StringRedisTemplate.opsForValue().set(REGISTER_CAPTCHA_PREFIX+email,codeNum+"",5*60, TimeUnit.SECONDS);

        emailService.sendMail(email,"【心芽】官方","【心芽】"+" 验证码："+codeNum+"，5分钟内有效，请勿泄露给他人");
        return Result.ok();
    }
}
