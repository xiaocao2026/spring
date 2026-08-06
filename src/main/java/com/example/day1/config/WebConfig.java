package com.example.day1.config;
import com.example.day1.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")           // 拦截所有路径
                .excludePathPatterns("/login", "/register", "/hello", "/info",
                        "/index.html",            // 演示前端页面
                        "/static/**",             // 静态资源
                        // ===== Knife4j / Swagger 文档相关路径 =====
                        "/doc.html",              // Knife4j 文档主页
                        "/v3/api-docs/**",        // OpenAPI 文档数据
                        "/swagger-ui/**",         // Swagger UI 资源
                        "/swagger-resources/**",   // Swagger 资源
                        "/webjars/**"             // Knife4j 依赖的前端资源
                );  // 排除这些路径
        // /login 和 /register 不需要 token
        // /hello 和 /info 是我们的测试接口，也先放开
    }
}
