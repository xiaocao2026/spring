package com.example.day1.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 接口文档配置。
 *
 * <p>仅定义用户侧 JWT 安全方案：除游客可访问的公开接口与运维接口外，
 * 其余接口均需请求头 {@code Authorization: Bearer <token>}。管理员接口使用同一令牌，
 * 但账号角色须为管理员，角色实时查库校验。</p>
 *
 * <p>运维接口（/api/ops/**、/api/stats/**）供独立 AI Agent 运维助手调用，
 * 保持无鉴权放行，不纳入安全方案。</p>
 *
 * <p>访问地址：{@code http://localhost:8080/doc.html}。
 * 文档页面右上角「Authorize」填入 JWT 即可调试需登录接口。</p>
 */
@Configuration
public class Knife4jConfig {

    /** 用户 JWT 安全方案名称，供 @SecurityRequirement 引用 */
    public static final String SECURITY_USER_TOKEN = "UserToken";

    @Bean
    public OpenAPI blogOpenAPI() {
        SecurityScheme userToken = new SecurityScheme()
                .name("Authorization")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("用户登录后返回的 JWT。格式：Bearer <token>。管理员接口同样使用此令牌，"
                        + "但需账号 role=3；角色实时查库校验，改角色/禁用后立即生效。游客可访问的公开接口无需填写。");

        return new OpenAPI()
                .info(new Info()
                        .title("博客系统 API 文档")
                        .version("v2.1")
                        .description("三级角色（游客/普通用户/管理员）。\n\n"
                                + "鉴权规则：游客仅可 GET 公开资源；写操作需登录；管理接口需管理员角色；"
                                + "运维接口 /api/ops/** 与 /api/stats/** 无鉴权放行（供 Agent 助手调用）。\n\n"
                                + "鉴权矩阵见 /docs/权限改造-配置与自测说明.md"))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_USER_TOKEN, userToken));
    }
}
