package com.example.day1.aop;

import com.example.day1.common.RequireRole;
import com.example.day1.common.Roles;
import com.example.day1.exception.BizException;
import com.example.day1.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

/**
 * 角色鉴权切面：拦截 @RequireRole 标注的方法。
 *
 * 关键设计：角色不写入 JWT。每次鉴权实时查库读取 role，
 * 这样管理员被降级或用户被提权后立即生效，不必等旧 token 过期。
 * 代价是每次受保护请求多一次查库，管理接口频率低，可接受。
 */
@Aspect
@Component
public class RoleAspect {

    @Autowired
    private UserService userService;

    @Before("@annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw BizException.unauthorized("无法获取请求上下文，请先登录");
        }

        HttpServletRequest request = attrs.getRequest();
        Object attr = request.getAttribute("userId");
        if (!(attr instanceof Integer)) {
            // 游客根本到不了这里（JwtInterceptor 会先拦截），此处是防御性校验
            throw BizException.unauthorized("请先登录");
        }
        Integer userId = (Integer) attr;

        Integer role = userService.findRoleById(userId);
        if (role == null) {
            throw BizException.forbidden("用户不存在或角色信息异常");
        }

        int[] allowed = requireRole.value();
        boolean pass = Arrays.stream(allowed).anyMatch(r -> r == role);
        if (!pass) {
            throw BizException.forbidden("需要管理员权限，当前角色无权访问");
        }
    }
}
