package com.demo.jwt.config;

import com.alibaba.fastjson2.JSON;
import com.demo.jwt.auth.service.impl.UserService;
import com.demo.jwt.common.ApiException;
import com.demo.jwt.common.ApiResp;
import com.demo.jwt.common.WhiteListProperties;
import com.demo.jwt.filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final AuthFilter authFilter;
    private final WhiteListProperties whiteListProperties;

    /**
     * 安全过滤链
     *
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                whiteListProperties.getSwaggerList().toArray(new String[0])
                        ).permitAll()

                        .requestMatchers(
                                whiteListProperties.getAuthList().toArray(new String[0])
                        ).permitAll()

                        .requestMatchers(
                                "/users/commonUser"
                        ).hasAuthority("COMMON_USER") // 匹配COMMON_USER权限

                        .requestMatchers(
                                "/users/roleUser"
                        ).hasAnyRole("USER") // 匹配包含ROLE_USER角色，自动添加ROLE_前缀

                        .requestMatchers(
                                "/users/roleAdmin"
                        ).hasRole("ADMIN") // 匹配ROLE_ADMIN角色

                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex ->
                        ex.accessDeniedHandler(customAccessDeniedHandler())
                                .authenticationEntryPoint(CustomAuthenticationEntryPoint())
                );

        return http.build();
    }

    /**
     * 认证提供者
     *
     * @return
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * 密码编码器
     *
     * @return
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     *
     * @param config
     * @return
     * @throws Exception
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * 自定义访问拒绝处理器
     * @return
     */
    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        return new AccessDeniedHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
                response.setContentType("application/json;charset=utf-8");
                ApiResp<Void> apiResp = ApiResp.fail(ApiException.ApiError.USER_NOT_HAVE_PERMISSION);
                PrintWriter writer = response.getWriter();
                writer.write(JSON.toJSONString(apiResp));
                writer.flush();
                writer.close();
            }
        };
    }

    @Bean
    public AuthenticationEntryPoint CustomAuthenticationEntryPoint() {
        return new AuthenticationEntryPoint() {
            @Override
            public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
                response.setContentType("application/json;charset=utf-8");
                ApiResp<Void> apiResp = ApiResp.fail(ApiException.ApiError.NEED_LOGIN);
                PrintWriter writer = response.getWriter();
                writer.write(JSON.toJSONString(apiResp));
                writer.flush();
                writer.close();
            }
        };
    }
}
