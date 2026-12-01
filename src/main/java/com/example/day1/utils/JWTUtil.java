package com.example.day1.utils;

import com.example.day1.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌工具类。
 *
 * <p>改造要点（对比原硬编码版本）：
 * <ol>
 *   <li>密钥与有效期从 {@link JwtProperties} 读取，不再硬编码；</li>
 *   <li>修正过期时间：原写法 10000*60*60*24 实为 10 天，现按配置默认 1 小时；</li>
 *   <li>保留原有静态方法签名，Controller 与拦截器调用点无需修改；</li>
 *   <li>角色信息不写入 JWT，鉴权时实时查库，保证角色变更立即生效。</li>
 * </ol>
 * </p>
 */
@Component
public class JWTUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JWTUtil.class);

    /** 默认开发密钥，与 JwtProperties 保持一致，仅用于未注入配置的兜底 */
    private static final String DEFAULT_SECRET = "dev-only-jwt-secret-please-change-32chars";
    private static final long DEFAULT_EXPIRE_MILLIS = 3600000L;
    private static final String CLAIM_USERNAME = "username";

    private static volatile SecretKey secretKey;
    private static volatile long expireMillis;

    private final JwtProperties properties;

    public JWTUtil(JwtProperties properties) {
        this.properties = properties;
    }

    /** 由 Spring 容器启动时初始化静态配置，兼容原有静态调用方式 */
    @PostConstruct
    public void init() {
        String secret = properties.getSecret();
        if (secret == null || secret.length() < 32) {
            LOGGER.warn("JWT 密钥长度不足 32 字符，已回退到开发默认密钥；生产环境必须配置 blog.jwt.secret");
            secret = DEFAULT_SECRET;
        }
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        long configured = properties.getExpireMillis();
        expireMillis = configured > 0 ? configured : DEFAULT_EXPIRE_MILLIS;
    }

    /**
     * 生成 JWT 令牌。
     *
     * @param userId   用户 ID，写入 subject
     * @param username 用户名，写入自定义 claim
     * @return 签名后的令牌字符串
     */
    public static String generateToken(Integer userId, String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireMillis);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USERNAME, username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 验证并解析 JWT。
     *
     * @param token 令牌字符串
     * @return 解析成功返回 Claims，失败返回 null
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            LOGGER.debug("JWT 解析失败：{}", e.getMessage());
            return null;
        }
    }

    /** 从 Claims 中获取用户 ID */
    public static Integer getUserId(Claims claims) {
        if (claims == null) {
            return null;
        }
        String subject = claims.getSubject();
        if (subject == null) {
            return null;
        }
        try {
            return Integer.parseInt(subject);
        } catch (NumberFormatException e) {
            LOGGER.debug("JWT subject 不是合法数字：{}", subject);
            return null;
        }
    }

    /** 从 Claims 中获取用户名 */
    public static String getUsername(Claims claims) {
        if (claims == null) {
            return null;
        }
        return claims.get(CLAIM_USERNAME, String.class);
    }

    /** 双重检查初始化，避免极端情况下配置类未被 Spring 扫描时 NPE */
    private static SecretKey getSecretKey() {
        if (secretKey == null) {
            synchronized (JWTUtil.class) {
                if (secretKey == null) {
                    secretKey = Keys.hmacShaKeyFor(DEFAULT_SECRET.getBytes(StandardCharsets.UTF_8));
                    expireMillis = DEFAULT_EXPIRE_MILLIS;
                }
            }
        }
        return secretKey;
    }
}
