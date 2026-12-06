package com.example.demo.interceptor;

import com.example.demo.config.JwtProperties;
import com.example.demo.exception.AuthException;
import com.example.demo.util.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 鉴权拦截器：在 Controller 方法执行前校验请求头里的 Token。
 *
 * 校验通过后把用户名放进 request attribute，后续 Controller / Service
 * 可以通过 request.getAttribute("currentUser") 拿到当前登录用户。
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /** 存入 request 的当前用户属性名 */
    public static final String CURRENT_USER = "currentUser";

    private final JwtUtils jwtUtils;
    private final JwtProperties properties;

    public JwtInterceptor(JwtUtils jwtUtils, JwtProperties properties) {
        this.jwtUtils = jwtUtils;
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        String authHeader = request.getHeader(properties.getHeader());

        // 1. 请求头缺失或格式不对（要求 Bearer <token>）
        if (!StringUtils.hasText(authHeader)
                || !authHeader.startsWith(properties.getTokenPrefix())) {
            throw new AuthException("未登录或 Token 缺失");
        }

        // 2. 取出纯 Token 字符串并解析校验
        String token = authHeader.substring(properties.getTokenPrefix().length()).trim();
        try {
            Claims claims = jwtUtils.parseClaims(token);
            request.setAttribute(CURRENT_USER, claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            // 签名错误、过期、格式错误统一按未授权处理
            throw new AuthException("Token 无效或已过期");
        }
        return true;
    }
}
