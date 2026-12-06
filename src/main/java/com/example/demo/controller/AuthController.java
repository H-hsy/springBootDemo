package com.example.demo.controller;

import com.example.demo.config.JwtProperties;
import com.example.demo.exception.AuthException;
import com.example.demo.util.JwtUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证接口：登录成功后签发 JWT。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtils jwtUtils;
    private final JwtProperties properties;

    public AuthController(JwtUtils jwtUtils, JwtProperties properties) {
        this.jwtUtils = jwtUtils;
        this.properties = properties;
    }

    /**
     * POST /auth/login?username=admin&password=123456
     *
     * 这里用内存账号演示流程。真实项目应改为：
     * 1. 查数据库拿到用户及 BCrypt 密码哈希；
     * 2. 用 BCryptPasswordEncoder.matches(raw, encoded) 校验；
     * 3. 通过后把 userId、role 等放进 claims 再签发。
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password) {
        if (!"admin".equals(username) || !"123456".equals(password)) {
            throw new AuthException("用户名或密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ADMIN");
        String token = jwtUtils.generateToken(username, claims);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("tokenType", "Bearer");
        result.put("expiresIn", properties.getExpiration() / 1000);
        return result;
    }
}
