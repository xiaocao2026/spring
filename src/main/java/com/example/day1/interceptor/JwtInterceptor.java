package com.example.day1.interceptor;

import com.example.day1.common.GuestAccessRule;
import com.example.day1.common.UserStatus;
import com.example.day1.service.UserService;
import com.example.day1.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 拦截器：全站统一鉴权入口。
 *
 * <p>核心职责（按阿里开发手册规范拆分）：
 * <ol>
 *   <li>由 {@link GuestAccessRule} 按「路径 + HTTP 方法」判定游客可访问范围；
 *   <li>公开接口若携带合法 token，仍解析并注入 userId，保持私密文章作者可看等原有功能；
 *   <li>非公开接口必须携带有效 token，否则返回 401 JSON；
 *   <li>实时查库校验账号状态，禁用用户的旧 token 立即失效；
 *   <li>鉴权成功将 userId、username 写入 request 属性，供下游 Controller 使用。</li>
 * </ol>
 * </p>
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtInterceptor.class);

    /** Bearer 前缀长度，含尾部空格 */
    private static final int BEARER_PREFIX_LENGTH = 7;

    /** Bearer 前缀 */
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        boolean guestAllowed = GuestAccessRule.isGuestAllowed(request);

        // 读取 token（可选）：公开接口带 token 时用于识别登录用户
        String authHeader = request.getHeader("Authorization");
        boolean hasToken = authHeader != null && authHeader.startsWith(BEARER_PREFIX);

        // 公开接口：无需登录。若携带 token 则尝试解析，失败时按游客处理，不阻断访问。
        if (guestAllowed) {
            if (hasToken) {
                injectUserIfValid(request, authHeader.substring(BEARER_PREFIX_LENGTH));
            }
            return true;
        }

        // 非公开接口：必须登录
        if (!hasToken) {
            writeUnauthorized(response, "未登录，请先登录");
            return false;
        }

        Integer userId = authenticate(request, authHeader.substring(BEARER_PREFIX_LENGTH), response);
        return userId != null;
    }

    /**
     * 严格鉴权：解析 token、校验状态、注入用户上下文。
     *
     * @return 用户 ID；校验失败返回 null（此时已写回错误响应）
     */
    private Integer authenticate(HttpServletRequest request, String token,
                                 HttpServletResponse response) throws Exception {
        Claims claims = JWTUtil.parseToken(token);
        if (claims == null) {
            writeUnauthorized(response, "token无效或已过期，请重新登录");
            return null;
        }

        Integer userId = JWTUtil.getUserId(claims);
        String username = JWTUtil.getUsername(claims);
        if (userId == null) {
            writeUnauthorized(response, "token缺少用户信息");
            return null;
        }

        // 实时查库校验账号状态：禁用用户即使持有未过期 token 也不放行
        Integer status = userService.findStatusById(userId);
        if (status != null && Integer.valueOf(UserStatus.DISABLED).equals(status)) {
            writeUnauthorized(response, "账号已被禁用，请联系管理员");
            return null;
        }

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        LOGGER.debug("JWT 鉴权成功：userId={}, username={}", userId, username);
        return userId;
    }

    /**
     * 宽松解析：仅注入用户上下文，不拦截请求，用于公开接口的身份识别。
     */
    private void injectUserIfValid(HttpServletRequest request, String token) {
        Claims claims = JWTUtil.parseToken(token);
        if (claims == null) {
            return;
        }
        Integer userId = JWTUtil.getUserId(claims);
        String username = JWTUtil.getUsername(claims);
        if (userId != null) {
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
        }
    }

    /** 统一写回 401 JSON，避免散落的 response 操作 */
    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
    }
}
