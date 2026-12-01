package com.example.day1.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性。
 *
 * <p>对应 application.properties 中的 blog.jwt.* 配置项。
 * 默认值仅用于本地开发，生产环境必须通过配置覆盖，
 * 并在启动校验中拒绝使用默认密钥。</p>
 */
@Component
@ConfigurationProperties(prefix = "blog.jwt")
public class JwtProperties {

    /** 签名密钥，长度至少 32 字符（256 位） */
    private String secret = "dev-only-jwt-secret-please-change-32chars";

    /** 令牌有效期（毫秒），默认 1 小时 */
    private long expireMillis = 3600000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpireMillis() {
        return expireMillis;
    }

    public void setExpireMillis(long expireMillis) {
        this.expireMillis = expireMillis;
    }
}
