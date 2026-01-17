package com.demo.jwt.handle;

import com.demo.jwt.annotation.CurrentUser;
import com.demo.jwt.auth.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {
    /**
     * 判断是否支持该参数
     *
     * @param parameter
     * @return
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 步骤1. 判断参数是否有 @CurrentUser 注解
        boolean hasAnnotation = parameter.hasParameterAnnotation(CurrentUser.class);
        Class<?> parameterType = parameter.getParameterType();
        return hasAnnotation && (String.class.equals(parameterType) || UserDTO.class.equals(parameterType));
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        // 步骤2.从上下文获取用户信息
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof UserDTO user)) {
            return null;
        }

        log.info("parameter type: {}", parameter.getParameterType());
        if (String.class.equals(parameter.getParameterType())) {
            return user.getUsername();
        } else if (UserDTO.class.equals(parameter.getParameterType())) {
            return user;
        }

        return null;
    }
}
