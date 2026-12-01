package com.example.day1.common;

/**
 * 用户账号状态常量。
 *
 * <p>数据库 user 表新增 status 字段：1=正常，0=禁用。
 * 禁用后该用户已签发的 JWT 立即失效（JwtInterceptor 实时查库校验）。</p>
 */
public final class UserStatus {

    /** 正常 */
    public static final int NORMAL = 1;

    /** 禁用 */
    public static final int DISABLED = 0;

    private UserStatus() {
        // 常量类，禁止实例化
    }
}
