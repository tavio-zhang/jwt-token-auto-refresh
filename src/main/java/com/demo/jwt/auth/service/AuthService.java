package com.demo.jwt.auth.service;

import com.demo.jwt.auth.dto.LoginDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

public interface AuthService {
    void login(@Valid LoginDTO loginInfo, HttpServletResponse response);

    void refreshTokens(HttpServletRequest request, HttpServletResponse response);

    void logout(String username, HttpServletResponse response);
}
