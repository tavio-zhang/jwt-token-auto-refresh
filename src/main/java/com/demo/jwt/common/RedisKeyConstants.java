package com.demo.jwt.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum RedisKeyConstants {
    ACCESS_TOKEN_KEY("token:access:"), // redis store access token key
    REFRESH_TOKEN_KEY("token:refresh:"), // redis store refresh token key
    ;

    private final String key;
}
