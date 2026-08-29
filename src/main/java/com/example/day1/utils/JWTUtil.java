package com.example.day1.utils;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
//负责生成和验证jwt令牌
/**
 * JWT 工具类
 * 负责生成和解析 JWT
 */
public class JWTUtil {

    // 密钥，用于签名。实际项目应写在配置文件里，这里先硬编码方便学习
    // 长度必须足够，至少 256 位（32 个字符以上）
    private static final String SECRET_STRING = "ThisIsASecretKeyForJwtAtLeast32Characters!";
    // 用密钥字符串生成 SecretKey 对象
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
            SECRET_STRING.getBytes(StandardCharsets.UTF_8)
    );

    // 过期时间：1小时（单位：毫秒）
    private static final long EXPIRE_TIME=10000*60*60*24;

    /**
     * 生成 JWT 令牌
     * @param userId 用户ID，我们会把这个信息存到 JWT 里
     * @return 生成的 JWT 字符串
     */
    public static String generateToken(Integer userId,String username){
        //当前时间
        Date now=new Date();
        //过期时间
        Date expiration=new Date(now.getTime()+EXPIRE_TIME);
        //构建jwt
        String token =Jwts.builder()
                .subject(String.valueOf(userId))   // 注意：转为 String           // 主题，存用户ID
                .claim("username", username)          // 自定义字段，存用户名
                .issuedAt(now)                        // 签发时间
                .expiration(expiration)               // 过期时间
                .signWith(SECRET_KEY)                 // 用密钥签名
                .compact();                           // 打包成最终字符串
        return token;
    }

    /**
     * 验证并解析 JWT 令牌
     * @param token JWT 字符串
     * @return 解析后的 Claims 对象，里面存着我们之前放进去的数据
     *         如果 JWT 过期或无效，会抛出异常
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(SECRET_KEY)  // 用相同的密钥验证签名
                    .build()
                    .parseSignedClaims(token)  // 解析
                    .getPayload();              // 获取载荷（我们存的数据）
        } catch (Exception e) {
            // 任何异常（过期、签名不对等）都返回 null
            System.err.println("JWT 解析失败：" + e.getMessage());
            return null;
        }
    }
//    从 JWT 中获取用户 ID
    public static Integer getUserId(Claims claims) {
        if (claims == null) return null;
        // JWT subject 存的是 userId，类型是 String
        String subject = claims.getSubject();
        if (subject == null) return null;
        try {
            return Integer.parseInt(subject);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    /**
     * 从 Claims 获取 username
     */
    public static String getUsername(Claims claims) {
        if (claims == null) return null;
        return claims.get("username", String.class);
    }

}
