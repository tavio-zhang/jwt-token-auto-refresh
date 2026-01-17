package com.demo.jwt.filter;

import com.demo.jwt.auth.dto.UserDTO;
import com.demo.jwt.auth.mapper.UserMapper;
import com.demo.jwt.common.*;
import com.demo.jwt.util.CookieUtil;
import com.demo.jwt.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {

    private final WhiteListProperties whiteListProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final StringRedisTemplate redisTemplate;
    private final UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.debug("AuthenticationFilter start, path: {}", request.getServletPath());

        String accessToken = CookieUtil.getCookieValue(request, CookieKeyConstants.ACCESS_COOKIE_KEY.getKey());
        String refreshToken = CookieUtil.getCookieValue(request, CookieKeyConstants.REFRESH_COOKIE_KEY.getKey());

        // 情况1. 没有任何token，直接放行，由Spring Security处理权限
        if (accessToken == null && refreshToken == null) {
            log.debug("No tokens found, proceeding without authentication");
            filterChain.doFilter(request, response);
            return;
        }

        String username = "";
        // 情况2. 有access token,且有效
        boolean needsRefresh = true;
        if (accessToken != null && JwtUtil.isValidToken(accessToken)) {
            Claims claims = JwtUtil.parseToken(accessToken);
            String tokenType = claims.get("type", String.class);
            String tokenUsername = claims.getSubject();
            // 检查token类型是否为access, 且与存储在Redis中的一致,防止伪造token
            if (JwtKeyConstants.ACCESS_TYPE.getType().equals(tokenType) && tokenUsername != null) {
                String storedAccessToken = redisTemplate.opsForValue().get(RedisKeyConstants.ACCESS_TOKEN_KEY.getKey() + tokenUsername);
                log.debug("storedAccessToken: {}", storedAccessToken);
                if (accessToken.equals(storedAccessToken)) {
                    username = tokenUsername;
                    needsRefresh = false;
                }
            }
        }

        // 情况3. access token无效，refresh token有效，重新生成token对
        if (needsRefresh && refreshToken != null && JwtUtil.isValidToken(refreshToken)) {
            log.info("Refresh token found, proceeding without authentication");
            username = JwtUtil.refreshToken(response, redisTemplate, refreshToken);
        }

        // 情况4. 获取到用户名，设置认证信息到SecurityContext
        if (!username.isEmpty() && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                var user = userMapper.findByUsername(username);
                if (user == null) {
                    log.warn("User not found in database: {}", username);
                    filterChain.doFilter(request, response);
                    return;
                }

                UserDTO userInfo = new UserDTO();
                BeanUtils.copyProperties(user, userInfo);
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userInfo, null,
                        Arrays.stream(userInfo.getRole() != null ? userInfo.getRole().split(",") : new String[]{"ROLE_USER"})
                                .map(String::trim)
                                .filter(role -> !role.isBlank())
                                .map(SimpleGrantedAuthority::new)
                                .toList()
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception e) {
                log.error("Failed to set authentication for user: {}", username, e);
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        boolean isSwaggerPath = whiteListProperties.getSwaggerList()
                .stream()
                .anyMatch(url -> pathMatcher.match(url, request.getServletPath()));

        boolean isAuthPath = whiteListProperties.getAuthList()
                .stream()
                .anyMatch(url -> pathMatcher.match(url, request.getServletPath()));
        return isSwaggerPath || isAuthPath;
    }
}
