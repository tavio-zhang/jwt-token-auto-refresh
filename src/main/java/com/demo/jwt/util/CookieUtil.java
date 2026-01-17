package com.demo.jwt.util;

import com.demo.jwt.common.CookieKeyConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;

public class CookieUtil {

    public static void addHttpCookie(HttpServletResponse response, String key, String value, Long expiresInSeconds) {
        Cookie cookie = new Cookie(key, value);
        cookie.setHttpOnly(true);
        cookie.setPath("/api");
        cookie.setMaxAge((int) (expiresInSeconds / 1000));
        response.addCookie(cookie);
    }

    public static String getCookieValue(HttpServletRequest request, String key) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        return Arrays.stream(cookies)
                .filter(cookie -> key.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    public static void cleanTokenCookies(HttpServletResponse response) {
        Cookie accessCookie = new Cookie(CookieKeyConstants.ACCESS_COOKIE_KEY.getKey(), null);
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/api");
        accessCookie.setMaxAge(0);
        response.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie(CookieKeyConstants.REFRESH_COOKIE_KEY.getKey(), null);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/api");
        refreshCookie.setMaxAge(0);
        response.addCookie(refreshCookie);
    }
}
