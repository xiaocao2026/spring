package com.example.day1.interceptor;

import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// @Component 交给 Spring 管理
@Component
public class JwtInterceptor implements HandlerInterceptor {

    // 在 Controller 方法执行之前调用
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 如果是 OPTIONS 请求（跨域预检），直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头里取 Authorization
        // 前端发请求时会在 Header 里加：Authorization: Bearer <token>
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录，请先登录\"}");
            return false;
        }

        // 去掉 "Bearer " 前缀，拿到真正的 token
        String token = authHeader.substring(7);

        // 验证 token
        Claims claims = JWTUtil.parseToken(token);
        if (claims == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期，请重新登录\"}");
            return false;
        }

        // 验证通过，把用户信息存到 request 里，方便后续的 Controller 使用
        request.setAttribute("userId", JWTUtil.getUserId(claims));
        request.setAttribute("username", JWTUtil.getUsername(claims));

        return true;  // 放行
    }
}
