package com.demo.jwt.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum JwtKeyConstants {
    ACCESS_TYPE("access"), // access token type
    REFRESH_TYPE("refresh") // refresh token type
    ;


    private String type;
}
