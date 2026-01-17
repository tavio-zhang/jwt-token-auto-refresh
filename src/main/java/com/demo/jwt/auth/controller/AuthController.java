package com.demo.jwt.auth.controller;

import com.demo.jwt.annotation.CurrentUser;
import com.demo.jwt.auth.dto.LoginDTO;
import com.demo.jwt.auth.dto.UserDTO;
import com.demo.jwt.auth.service.AuthService;
import com.demo.jwt.common.ApiResp;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResp<String> login(@Valid @RequestBody LoginDTO loginInfo, HttpServletResponse response) {
        authService.login(loginInfo, response);
        return ApiResp.success("Login Successful");
    }

    @PostMapping("/refresh")
    public ApiResp<String> refresh(HttpServletRequest request, HttpServletResponse response) {
        authService.refreshTokens(request, response);
        return ApiResp.success("Tokens Refreshed Successfully");
    }

    @GetMapping("/logout")
    public ApiResp<String> logout(@CurrentUser String username, HttpServletResponse response) {
        log.info("logout user: {}", username);
        authService.logout(username, response);
        return ApiResp.success("Logout Successful");
    }
}
