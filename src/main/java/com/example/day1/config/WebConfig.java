package com.example.day1.config;

import com.example.day1.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类：注册全站统一的 JWT 拦截器。
 *
 * <p>放行规则由 {@code GuestAccessRule} 按「路径 + HTTP 方法」集中判定，不再使用
 * WebConfig 的 excludePathPatterns（该方式无法区分 HTTP 方法，易造成写接口越权）。</p>
 *
 * <p>运维接口 /api/ops/** 与 /api/stats/** 无条件放行，供独立 AI Agent 运维助手调用，
 * 保持原有调用方式不变（无需任何鉴权头）。</p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截所有路径，放行判定交给 JwtInterceptor 内部的 GuestAccessRule
        registry.addInterceptor(jwtInterceptor).addPathPatterns("/**");
    }
}
