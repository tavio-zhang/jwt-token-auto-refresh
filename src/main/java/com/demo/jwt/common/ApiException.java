package com.demo.jwt.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
public class ApiException extends RuntimeException {
    private Integer code;

    private String message;

    public ApiException(ApiError apiError) {
        this.code = apiError.getCode();
        this.message = apiError.getMsg();
    }

    @Getter
    @AllArgsConstructor
    public enum ApiError {
        APP_ERROR(2001, "系统异常，请稍后重试"),
        VALIDATION_ERROR(2002, "参数校验失败"),
        LOGIN_FAILED(2003, "账号或密码错误"),
        INVALID_TOKEN(2004, "无效的令牌"),
        DISABLED_ACCOUNT(2005, "账号已被禁用"),
        USER_NOT_HAVE_PERMISSION(2006, "用户没有权限执行该操作"),
        NEED_LOGIN(2007, "需要登录后操作"),


        ;

        private final Integer code;

        private final String msg;
    }
}