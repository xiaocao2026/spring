package com.example.day1.config;
import com.example.day1.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类
 * 配置拦截器放行规则
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")           // 拦截所有路径
                .excludePathPatterns(
                        // ===== 前端页面（静态资源） =====
                        "/", "/index.html", "/login.html", "/register.html",
                        "/article.html", "/dashboard.html", "/messages.html",
                        "/user.html", "/settings.html",   // 关键：放行 settings.html
                        "/css/**", "/js/**", "/images/**", "/favicon.ico",

                        // ===== 认证接口 =====
                        "/login", "/register", "/hello", "/info",

                        // ===== Knife4j / Swagger 文档 =====
                        "/doc.html", "/v3/api-docs/**", "/swagger-ui/**",
                        "/swagger-resources/**", "/webjars/**",

                        // ===== 公开接口 =====
                        "/public/**",
                        "/users/*",                       // 用户公开主页
                        "/users/*/follow-stats",          // 关注统计
                        "/users/*/follow-status",         // 关键：关注状态（互关判断）
                        "/users/*/following",             // 关注列表
                        "/users/*/followers",              // 粉丝列表
                        "/users/*/mutual",                     // 关键：互关列表
                        "/api/stats/**",     // AI Agent 统计接口，放行/api/ops/**/api/ops/**
                        "/api/ops/**"

                );
       }
}
