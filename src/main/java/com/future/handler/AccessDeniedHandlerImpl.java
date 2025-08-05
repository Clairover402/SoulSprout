package com.future.handler;

import cn.hutool.json.JSONUtil;
import com.future.allUtils.utils.WebUtils;
import com.future.domain.Result;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        String Json = JSONUtil.toJsonStr(Result.fail("您的权限不足！"));
        //处理异常
        WebUtils.renderString(response,Json);
    }
}
