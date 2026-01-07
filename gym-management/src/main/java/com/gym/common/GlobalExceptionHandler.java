package com.gym.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // 处理认证异常
    @ExceptionHandler(AuthenticationException.class)
    public Result<String> handleAuthenticationException(AuthenticationException e) {
        String message = "认证失败";
        if (e instanceof BadCredentialsException) {
            message = "用户名或密码错误";
        } else if (e instanceof UsernameNotFoundException) {
            message = "用户不存在";
        }
        return Result.error(HttpStatus.UNAUTHORIZED.value(), message);
    }
    
    // 处理注册异常
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        if ("用户名已存在".equals(e.getMessage()) || "手机号已注册".equals(e.getMessage())) {
            return Result.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        }
        return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务器内部错误");
    }
    
    // 处理权限不足异常
    @ExceptionHandler(AccessDeniedException.class)
    public Result<String> handleAccessDeniedException(AccessDeniedException e) {
        return Result.error(HttpStatus.FORBIDDEN.value(), "权限不足");
    }
    
    // 处理参数校验异常
    @ExceptionHandler(BindException.class)
    public Result<String> handleBindException(BindException e) {
        List<FieldError> fieldErrors = e.getFieldErrors();
        String message = fieldErrors.stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return Result.error(HttpStatus.BAD_REQUEST.value(), message);
    }
    
    // 处理其他异常
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 记录异常日志
        e.printStackTrace();
        return Result.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误");
    }
}