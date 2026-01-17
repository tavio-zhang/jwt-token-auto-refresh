package com.demo.jwt.auth.controller;

import com.demo.jwt.annotation.CurrentUser;
import com.demo.jwt.auth.dto.UserDTO;
import com.demo.jwt.common.ApiResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    @PostMapping("/roleUser")
    public ApiResp<String> testRoleUser(@CurrentUser String username) {
        log.debug("username: {}", username);
        return ApiResp.success("roleUser access successful");
    }

    @GetMapping("/roleAdmin")
    public ApiResp<String> testRoleAdmin(@CurrentUser String username) {
        log.debug("username: {}", username);
        return  ApiResp.success("roleAdmin access successful");
    }

    @PostMapping("/commonUser")
    public ApiResp<String> testCommonUser(@CurrentUser UserDTO userInfo) {
        log.debug("userInfo: {}", userInfo);
        return ApiResp.success("commonUser access successful");
    }

    @GetMapping("/roleUser1")
    public ApiResp<String> testRoleUser1(@CurrentUser UserDTO userInfo) {
        log.debug("userInfo: {}", userInfo);
        return ApiResp.success("roleUser access successful");
    }
}
