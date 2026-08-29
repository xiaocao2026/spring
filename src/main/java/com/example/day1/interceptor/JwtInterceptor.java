package com.example.day1.interceptor;

import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
/**
 * JWT 拦截器
 * 验证请求头中的 Authorization: Bearer <token>
 * 验证通过后将 userId 和 username 存入 request 属性
 */
// @Component 交给 Spring 管理
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // CORS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // ===== 公开 GET 请求处理：评论查询、文章公开浏览 =====
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // 公开的 GET 请求放行
        if ("GET".equalsIgnoreCase(method)) {
            // 查询评论的 GET 请求放行
            if (uri.matches("/articles/\\d+/comments")) {
                return true;
            }
            // 公开文章浏览的 GET 请求放行（但私密文章需要 token）
            // 这里放行，Controller 里做私密校验
        }

        // 从请求头获取 Authorization
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录，请先登录\"}");
            return false;
        }

        // 提取 token
        String token = authHeader.substring(7);

        // 解析 token
        Claims claims = JWTUtil.parseToken(token);
        if (claims == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期，请重新登录\"}");
            return false;
        }

        // 获取 userId 和 username
        Integer userId = JWTUtil.getUserId(claims);
        String username = JWTUtil.getUsername(claims);

        if (userId == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"token缺少用户信息\"}");
            return false;
        }

        // ===== 关键：写入 request 属性 =====
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);

        System.out.println("=== 拦截器解析成功：userId=" + userId + ", username=" + username + " ===");
        return true;
    }
}
