package com.demo.jwt.annotation;

import io.swagger.v3.oas.annotations.Parameter;

import java.lang.annotation.*;

/**
 * 自定义注解：标记需要注入当前登录用户信息的参数
 */
@Target(ElementType.PARAMETER) // 仅用于方法参数
@Retention(RetentionPolicy.RUNTIME) // 运行时可见，供解析器识别
@Documented
@Parameter(hidden = true) // 在 Swagger 文档中隐藏该参数
public @interface CurrentUser {
}
