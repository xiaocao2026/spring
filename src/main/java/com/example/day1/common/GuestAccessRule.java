package com.example.day1.common;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * 游客访问规则：集中定义「无需登录即可访问」的路径集合。
 *
 * <p>设计背景：Spring MVC 的 excludePathPatterns 只能按路径匹配，无法区分 HTTP 方法，
 * 曾导致 /users/* 把改头像、改昵称、改密码等写接口一并放行给游客。现改为在
 * JwtInterceptor 内调用本规则，按「路径 + HTTP 方法」双维度判定，消除越权隐患。</p>
 *
 * <p>权限边界：
 * <ol>
 *   <li>游客：静态页面、登录注册、接口文档、公开文章/评论列表、用户公开主页与关注统计；</li>
 *   <li>运维接口：/api/ops/** 与 /api/stats/** 供独立 AI Agent 运维助手调用，无条件放行，
 *       保持原有调用方式不变；</li>
 *   <li>其余接口（含关注、私信、评论、点赞、分享等所有写操作及管理接口）一律要求登录。</li>
 * </ol>
 * </p>
 */
public final class GuestAccessRule {

    /** 用户公开主页：GET /users/{id} */
    private static final Pattern USER_PROFILE = Pattern.compile("^/users/\\d+$");

    /** 用户公开关注数据：GET /users/{id}/follow-stats 等 */
    private static final Pattern USER_FOLLOW_QUERY =
            Pattern.compile("^/users/\\d+/(follow-stats|follow-status|following|followers|mutual)$");

    /** 公开评论列表：GET /articles/{id}/comments */
    private static final Pattern ARTICLE_COMMENTS = Pattern.compile("^/articles/\\d+/comments$");

    /** HTTP 方法：GET */
    private static final String METHOD_GET = "GET";

    /** HTTP 方法：OPTIONS（CORS 预检） */
    private static final String METHOD_OPTIONS = "OPTIONS";

    /** 无条件放行的页面与认证路径 */
    private static final Set<String> OPEN_PATHS = Set.of(
            "/", "/index.html", "/login.html", "/register.html",
            "/article.html", "/dashboard.html", "/messages.html",
            "/user.html", "/settings.html", "/admin.html", "/favicon.ico",
            "/login", "/register", "/hello", "/info"
    );

    /** 无条件放行的路径前缀：静态资源、接口文档、运维接口 */
    private static final String[] OPEN_PREFIXES = {
            "/css/", "/js/", "/images/",
            "/doc.html", "/v3/api-docs/", "/swagger-ui/",
            "/swagger-resources/", "/webjars/",
            "/api/ops/", "/api/stats/"
    };

    /** 仅 GET 方法放行的路径前缀 */
    private static final String[] GET_ONLY_PREFIXES = {"/public/"};

    private GuestAccessRule() {
        // 工具类，禁止实例化
    }

    /**
     * 判断请求是否属于游客可访问范围。
     *
     * @param request 当前 HTTP 请求
     * @return true 表示放行（游客可访问），false 表示需要登录鉴权
     */
    public static boolean isGuestAllowed(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        // CORS 预检请求直接放行
        if (METHOD_OPTIONS.equalsIgnoreCase(method)) {
            return true;
        }

        // 无条件放行的页面与认证接口
        if (OPEN_PATHS.contains(uri)) {
            return true;
        }

        // 前缀匹配：静态资源、接口文档、运维接口（运维接口保持无鉴权，供 Agent 助手调用）
        for (String prefix : OPEN_PREFIXES) {
            if (uri.startsWith(prefix)) {
                return true;
            }
        }

        // 仅 GET 放行的公开数据接口
        if (METHOD_GET.equalsIgnoreCase(method)) {
            for (String prefix : GET_ONLY_PREFIXES) {
                if (uri.startsWith(prefix)) {
                    return true;
                }
            }
            if (USER_PROFILE.matcher(uri).matches()
                    || USER_FOLLOW_QUERY.matcher(uri).matches()
                    || ARTICLE_COMMENTS.matcher(uri).matches()) {
                return true;
            }
        }
        return false;
    }
}
