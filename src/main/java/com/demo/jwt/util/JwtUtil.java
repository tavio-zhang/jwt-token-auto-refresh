package com.demo.jwt.util;

import com.demo.jwt.common.ApiException;
import com.demo.jwt.common.CookieKeyConstants;
import com.demo.jwt.common.JwtKeyConstants;
import com.demo.jwt.common.RedisKeyConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JwtUtil {

    private static final String SECRET = "mySecretKeyForJwtTokenGenerationThatIsLongEnoughForHS256Algorithm2024";
    private static final long ACCESS_TOKEN_EXP = 30 * 60 * 1000; // Access token expiration time: 30 minutes
    private static final long REFRESH_TOKEN_EXP = 7 * 24 * 60 * 60 * 1000; // Refresh token expiration time: 7 days

    /**
     * 生成 access token
     *
     * @param username
     * @return
     */
    public static String genAccessToken(String username) {
        return genToken(username, ACCESS_TOKEN_EXP, JwtKeyConstants.ACCESS_TYPE.getType());
    }

    /**
     * 生成 refresh token
     *
     * @param username
     * @return
     */
    public static String genRefreshToken(String username) {
        return genToken(username, REFRESH_TOKEN_EXP, JwtKeyConstants.REFRESH_TYPE.getType());
    }

    /**
     * 生成 token
     *
     * @param username
     * @param expiration
     * @param tokenType
     * @return
     */
    private static String genToken(String username, long expiration, String tokenType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", tokenType);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 获取签名密钥
     *
     * @return
     */
    private static SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public static long getAccessTokenExp() {
        return ACCESS_TOKEN_EXP;
    }

    public static long getRefreshTokenExp() {
        return REFRESH_TOKEN_EXP;
    }

    /**
     * 解析 token
     *
     * @param token
     * @return
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new ApiException(ApiException.ApiError.INVALID_TOKEN);
        }
    }

    /**
     * 验证 token 是否有效
     *
     * @param token
     * @return
     */
    public static boolean isValidToken(String token) {
        try {
            Claims claims = parseToken(token);
            // 检查过期时间, 如果过期则返回 false
            return !claims.getExpiration().before(new Date());
        } catch (ApiException e) {
            return false;
        }
    }

    /**
     * 刷新 token 对
     * @param response
     * @param redisTemplate
     * @param oldRefreshToken
     * @return
     */
    public static String refreshToken(HttpServletResponse response, StringRedisTemplate redisTemplate, String oldRefreshToken) {
        // 用旧的 refresh token 解析出用户名，并生成新的 token 对
        Claims claims = parseToken(oldRefreshToken);

        // 验证token类型是否为refresh
        String tokenType = claims.get("type", String.class);
        if (!JwtKeyConstants.REFRESH_TYPE.getType().equals(tokenType)) {
            throw new ApiException(ApiException.ApiError.INVALID_TOKEN);
        }

        String username = claims.getSubject();
        if (username == null || username.isEmpty()) {
            throw new ApiException(ApiException.ApiError.INVALID_TOKEN);
        }

        // 验证与Redis中存储的refresh token是否一致,一致则删除旧的token
        String storedRefreshToken = redisTemplate.opsForValue().get(RedisKeyConstants.REFRESH_TOKEN_KEY.getKey() + username);
        if (!oldRefreshToken.equals(storedRefreshToken)) {
            throw new ApiException(ApiException.ApiError.INVALID_TOKEN);
        }
        redisTemplate.delete(RedisKeyConstants.REFRESH_TOKEN_KEY.getKey() + username);

        String newAccessToken = genAccessToken(username);
        String newRefreshToken = JwtUtil.genRefreshToken(username);

        storeTokens(response, redisTemplate, username, newAccessToken, newRefreshToken);

        return username;
    }

    public static void storeTokens(HttpServletResponse response, StringRedisTemplate redisTemplate, String username, String accessToken, String refreshToken) {
        // 保存到Redis，防止伪造JWT令牌
        String accessKey = RedisKeyConstants.ACCESS_TOKEN_KEY.getKey() + username;
        String refreshKey = RedisKeyConstants.REFRESH_TOKEN_KEY.getKey() + username;
        redisTemplate.opsForValue().set(accessKey, accessToken, JwtUtil.getAccessTokenExp(), TimeUnit.MILLISECONDS);
        redisTemplate.opsForValue().set(refreshKey, refreshToken, JwtUtil.getRefreshTokenExp(), TimeUnit.MILLISECONDS);

        //  将令牌添加到HTTP响应的Cookie中
        CookieUtil.addHttpCookie(response, CookieKeyConstants.ACCESS_COOKIE_KEY.getKey(), accessToken, JwtUtil.getAccessTokenExp());
        CookieUtil.addHttpCookie(response, CookieKeyConstants.REFRESH_COOKIE_KEY.getKey(), refreshToken, JwtUtil.getRefreshTokenExp());
    }
}
