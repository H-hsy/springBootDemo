package com.example.demo.util;

import com.example.demo.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

/**
 * JWT 签发与校验工具类。
 *
 * 一个 JWT 由三段组成：Header.Payload.Signature，用 "." 拼接。
 * 这里使用 HS256（HMAC-SHA256）对称签名：同一个密钥既用来签发也用来校验，
 * 所以服务端必须保管好 secret，一旦泄露任何人都能伪造 Token。
 */
@Component
public class JwtUtils {

    private final JwtProperties properties;

    /** 签名密钥只在构造时创建一次，避免每次签发/校验都重复转换 */
    private final Key signKey;

    public JwtUtils(JwtProperties properties) {
        this.properties = properties;
        this.signKey = Keys.hmacShaKeyFor(
                properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发 Token。
     *
     * @param subject 用户标识（通常是 username 或 userId）
     * @param claims  自定义载荷，例如角色、权限
     */
    public String generateToken(String subject, Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims == null ? Collections.emptyMap() : claims)
                .setSubject(subject)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + properties.getExpiration()))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并校验 Token。
     * 会同时验证签名、过期时间；失败时抛 JwtException 的子类：
     * ExpiredJwtException（过期）、SignatureException（签名不匹配）、
     * MalformedJwtException（格式错误）等。
     */
    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /** 从 Token 中取用户标识 */
    public String getSubject(String token) {
        return parseClaims(token).getSubject();
    }

    /** 校验 Token 是否合法，合法返回 true */
    public boolean validate(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
