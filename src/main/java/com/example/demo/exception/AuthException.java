package com.example.demo.exception;

/**
 * 认证/鉴权失败时抛出的业务异常，由 GlobalExceptionHandler 统一转成 401 响应。
 */
public class AuthException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AuthException(String message) {
        super(message);
    }
}
