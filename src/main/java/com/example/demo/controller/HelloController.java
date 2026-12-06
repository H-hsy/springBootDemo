package com.example.demo.controller;

import com.example.demo.interceptor.JwtInterceptor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.Duration;


@RestController
public class HelloController {

    private final StringRedisTemplate stringRedisTemplate;

    public HelloController(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, Spring Boot";
    }

    /**
     * 演示从拦截器的 request attribute 中取出当前登录用户。
     */
    @GetMapping("/me")
    public String me(HttpServletRequest request) {
        return "当前登录用户：" + request.getAttribute(JwtInterceptor.CURRENT_USER);
    }

    /**
     * 插入缓存数据：POST /cache?key=foo&value=bar&expireSeconds=3600
     */
    @PostMapping("/cache")
    public String setCache(@RequestParam String key,
                           @RequestParam String value,
                           @RequestParam(defaultValue = "3600") long expireSeconds) {
        stringRedisTemplate.opsForValue().set(key, value, Duration.ofSeconds(expireSeconds));
        return "OK";
    }

    /**
     * 查询缓存数据：GET /cache/foo，不存在时返回 null
     */
    @GetMapping("/cache/{key}")
    public String getCache(@PathVariable String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存数据：DELETE /cache/foo
     */
    @DeleteMapping("/cache/{key}")
    public String deleteCache(@PathVariable String key) {
        return stringRedisTemplate.delete(key) ? "OK" : "NOT_FOUND";
    }

}
