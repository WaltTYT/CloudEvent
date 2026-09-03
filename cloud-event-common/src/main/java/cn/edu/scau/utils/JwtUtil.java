package cn.edu.scau.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类
 * 提供 Token 的生成和解析功能，密钥固定为 "scau"，有效期 1 小时
 */
public class JwtUtil {
    private static final String KEY = "scau";

    /**
     * 生成 JWT Token
     * @param claims 存储在 Token 中的声明信息（如用户 ID、用户名）
     * @return JWT 字符串
     */
    public static String getToken(Map<String, Object> claims) {
        return JWT.create()
                .withClaim("claims", claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                .sign(Algorithm.HMAC256(KEY));
    }

    /**
     * 解析 JWT Token
     * @param token JWT 字符串
     * @return Token 中存储的声明信息
     */
    public static Map<String, Object> parseeToken(String token) {
        return JWT.require(Algorithm.HMAC256(KEY))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }
}
