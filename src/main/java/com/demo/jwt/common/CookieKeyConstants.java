package com.demo.jwt.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CookieKeyConstants {

    ACCESS_COOKIE_KEY("access_token"), // access token cookie key
    REFRESH_COOKIE_KEY("refresh_token") // refresh token cookie key
    ;

    private String key;
}
