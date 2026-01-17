package com.demo.jwt.auth.service.impl;

import com.demo.jwt.auth.dto.LoginDTO;
import com.demo.jwt.auth.service.AuthService;
import com.demo.jwt.common.ApiException;
import com.demo.jwt.common.CookieKeyConstants;
import com.demo.jwt.common.RedisKeyConstants;
import com.demo.jwt.util.CookieUtil;
import com.demo.jwt.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void login(LoginDTO loginInfo, HttpServletResponse response) {
        // 1. 验证用户名和密码
        Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginInfo.getUsername(),
                        loginInfo.getPassword()
                )
        );

        String username = authenticate.getName();
        // 2. 生成JWT令牌，包括访问令牌和刷新令牌
        String accessToken = JwtUtil.genAccessToken(username);
        String refreshToken = JwtUtil.genRefreshToken(username);

        // 3. 保存到Redis，防止伪造JWT令牌 && 将令牌添加到HTTP响应的Cookie中
        JwtUtil.storeTokens(response, redisTemplate, username, accessToken, refreshToken);
    }

    @Override
    public void refreshTokens(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = CookieUtil.getCookieValue(request, CookieKeyConstants.REFRESH_COOKIE_KEY.getKey());
        // 1. 校验旧refresh令牌
        if (refreshToken == null || !JwtUtil.isValidToken(refreshToken)) {
            throw new ApiException(ApiException.ApiError.NEED_LOGIN);
        }

        // 2. 刷新令牌对，并更新到Redis和Cookie
        JwtUtil.refreshToken(response, redisTemplate, refreshToken);
    }

    @Override
    public void logout(String username, HttpServletResponse response) {
        String storeAccessKey = RedisKeyConstants.ACCESS_TOKEN_KEY.getKey() + username;
        String storeRefreshKey = RedisKeyConstants.REFRESH_TOKEN_KEY.getKey() + username;
        // 1. 从Redis删除存储的令牌
        redisTemplate.delete(storeAccessKey);
        redisTemplate.delete(storeRefreshKey);
        // 2. 从Cookie删除令牌
        CookieUtil.cleanTokenCookies(response);
    }
}
