package com.future.allUtils.utils;

import com.future.domain.LoginUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {
    /**
     * 获取当前登录用户的 userId
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RuntimeException("用户未登录");
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof LoginUserDetails)) {
            throw new RuntimeException("用户信息格式错误");
        }

        return ((LoginUserDetails) principal).getUser().getId();
    }

    /**
     * 获取当前登录用户的完整信息为 LoginUserDetails 类型
     */
    public static LoginUserDetails getCurrentUser() {
        // 逻辑类似，返回 LoginUserDetails 对象
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RuntimeException("用户未登录");
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof LoginUserDetails)) {
            throw new RuntimeException("用户信息格式错误");
        }

        return (LoginUserDetails) principal;
    }
}