package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置项，对应 application.yml 中的 {@code jwt.*}。
 *
 * @ConfigurationProperties 把配置文件里的值按前缀绑定到同名字段：
 * jwt.secret -> secret，jwt.token-prefix -> tokenPrefix（松散绑定）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * 签名密钥。HS256 要求密钥至少 256 bit（即 32 字节），
     * 生产环境务必通过环境变量覆盖，且不要写进代码仓库。
     */
    private String secret = "spring-boot-demo-jwt-secret-key-please-change-me";

    /** Token 有效期，单位毫秒，默认 2 小时 */
    private long expiration = 2 * 60 * 60 * 1000L;

    /** 携带 Token 的请求头名称 */
    private String header = "Authorization";

    /** Token 前缀，注意末尾的空格 */
    private String tokenPrefix = "Bearer ";
}
