//package com.future.service.Impl;
//
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.future.domain.Role;
//import com.future.domain.User;
//import com.future.mapper.RoleMapper;
//import com.future.mapper.UserMapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.DisabledException;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//
//import java.util.List;
//
//public class UserDetailsServiceImpl implements UserDetailsService {
//    @Autowired
//    private UserMapper userMapper;
//    @Autowired
//    private RoleMapper roleMapper;
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(User::getUsername, username);
//        UserDetails user = (UserDetails) userMapper.selectOne(wrapper);
//
//        if (user == null) {
//            throw new UsernameNotFoundException("用户不存在");
//        }
//
//        // 2. 加载角色和权限
//        LambdaQueryWrapper<Role> wrapper1 = new LambdaQueryWrapper<>();
//        wrapper1.eq(Role::getId, user.getId());
//        List<Role> roles = roleMapper.selectList(wrapper1);
//        roles.forEach(role -> {
//            user.setRole(role.getRole_name());
//        });
//
//        // 3. 检查账户状态
//        if (!user.isEnabled()) {
//            throw new DisabledException("用户已被禁用");
//        }
//        return user;
//    }
//}
