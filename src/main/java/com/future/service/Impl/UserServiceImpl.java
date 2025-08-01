package com.future.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.allUtils.enums.RoleEnum;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.RegexPatterns;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.PasswordDTO;
import com.future.domain.DTO.RoleCertificationDTO;
import com.future.domain.DTO.UserDTO;
import com.future.mapper.CertificationMapper;
import com.future.mapper.UserMapper;
import com.future.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

import static com.future.allUtils.constants.RedisCacheConstants.CAPTCHA_PREFIX;
import static com.future.allUtils.constants.RedisConstants.LOGIN_USER_KEY;
import static com.future.allUtils.constants.RedisConstants.LOGIN_USER_TTL;
import static com.future.allUtils.utils.RegexPatterns.EMAIL_REGEX;
import static net.sf.jsqlparser.util.validation.metadata.NamedObject.user;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private CacheClient cacheClient;
    @Autowired
    private CertificationMapper certificationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    //用户申请成为老师、心理医生
    public Result roleCertification(RoleCertificationDTO dto) {

        //1.表单详细身份填写
        User user = SecurityUtils.getCurrentUser().getUser();
        if(user==null){
            return Result.fail("请重新登录");
        }

        //2.校验
        if(!dto.getIdCard().matches(RegexPatterns.ID_CARD_REGEX)){
            return Result.fail("身份证号格式有误");
        }
        if(!dto.getPhone().matches(RegexPatterns.PHONE_REGEX)){
            return Result.fail("手机号格式有误");
        }

        RoleEnum role = RoleEnum.getByRoleName(dto.getRole());
        if (role==null){
            return Result.fail("请选择正确的身份");
        }

        Certification certification = new Certification();
        certification.setUserId(user.getId());
        certification.setRole(dto.getRole());
        certification.setRealName(dto.getRealName());
        certification.setIdCard(dto.getIdCard());
        certification.setPhone(dto.getPhone());
        certification.setAddress(dto.getAddress());

        LambdaQueryWrapper<Certification> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Certification::getUserId,user.getId());
        lqw.eq(Certification::getRole,dto.getRole());
        if(certificationMapper.selectOne(lqw)!=null){
            return Result.fail("请勿重复申请");
        }
        try {
            //2.数据库插入申请信息
            certificationMapper.insert(certification);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }


        return Result.ok();
    }

    @Override
    public Result getUserInfo() {
        User user = SecurityUtils.getCurrentUser().getUser();
        UserDTO userDTO = new UserDTO();
        userDTO.setAccount(user.getAccount());
        userDTO.setEmail(user.getEmail());

        RoleEnum roleEnum= RoleEnum.getByRoleId(user.getRole());
        if (roleEnum != null) {
            userDTO.setRole(roleEnum.getRoleName());
        }
        userDTO.setAvatar(user.getAvatar());
        userDTO.setUsername(user.getUsername());
        userDTO.setGender(user.getGender());
        userDTO.setBio(user.getBio());
        userDTO.setStatus(user.getStatus());
        userDTO.setIsCertified(user.getIsCertified());
        userDTO.setLastLoginAt(String.valueOf(user.getLastLoginAt()));
        userDTO.setCreatedAt(String.valueOf(user.getCreatedAt()));
        userDTO.setUpdatedAt(String.valueOf(user.getUpdatedAt()));
        userDTO.setAddress(user.getAddress());
        return Result.ok(userDTO);
    }


    @Override
        public Result updatePassword(PasswordDTO  dto) {
        //1.校验邮箱格式
        if(!StringUtils.hasText(dto.getEmail())){
            return Result.fail("邮箱不能为空");
        }
        if(!StringUtils.hasText(dto.getCaptcha())){
            return Result.fail("验证码错误");
        }
        if (!dto.getEmail().matches(EMAIL_REGEX)){
            System.out.println(dto.getEmail()+"666");
            return Result.fail("邮箱格式有误");
        }


        //校验邮箱
        LoginUserDetails currentUser = SecurityUtils.getCurrentUser();
        User user = currentUser.getUser();
        if(!dto.getEmail().equals(user.getEmail())){
            System.out.println(dto.getEmail());
            System.out.println(user.getEmail());
            return Result.fail("邮箱错误");
        }

        String cacheCode = stringRedisTemplate.opsForValue().get(CAPTCHA_PREFIX+ dto.getEmail());
        //校验验证码
        if (!StringUtils.hasText(cacheCode)) {
            return Result.fail("验证码不存在或已过期");
        }
        if (!cacheCode.equals(dto.getCaptcha())) {
            return Result.fail("验证码错误");
        }


        //校验新密码格式
        if(!dto.getNewPassword().matches(RegexPatterns.PASSWORD_REGEX)){
            return Result.fail("密码格式有误,应为8-20位，包含大小写字母、数字和特殊符号（!@#$%^&*）" );
        }

        user.setPassword(bCryptPasswordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        currentUser.setUser(user);
       cacheClient.set(LOGIN_USER_KEY+user.getId(),currentUser,cacheClient.randomObjectTimes(LOGIN_USER_TTL), TimeUnit.SECONDS);

        return Result.ok("密码修改成功");
    }
}
