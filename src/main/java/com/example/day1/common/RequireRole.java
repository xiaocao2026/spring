package com.example.day1.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色校验注解：标注在 Controller 类或方法上，限制可访问的角色。
 *
 * 用法示例：
 *   @RequireRole                        // 默认仅管理员
 *   @RequireRole(Roles.USER)            // 普通用户及以上（含管理员）
 *   @RequireRole({Roles.USER, Roles.ADMIN})
 *
 * 校验逻辑由 RoleAspect 切面完成：从 request  attribute 取 userId，实时查库读取 role。
 * 游客（未登录）会被 JwtInterceptor 提前拦截返回 401，不会走到这里。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    /** 允许访问的角色，默认仅管理员 */
    int[] value() default Roles.ADMIN;
}
