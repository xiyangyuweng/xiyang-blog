package com.xiyang.my_blog.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

// 后台接口登录拦截器，未登录时直接返回 JSON 401。
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {

    // 登录接口放行，其余后台接口要求 Session 中存在管理员 ID。
    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null
                && session.getAttribute("loginUserId") != null) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                "{\"resultCode\":401,"
                        + "\"message\":\"请先登录\","
                        + "\"data\":null}"
        );

        return false;
    }
}
