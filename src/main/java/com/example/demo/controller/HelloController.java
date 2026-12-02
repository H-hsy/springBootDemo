package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
public class HelloController {

    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;

    public HelloController(UserMapper userMapper, StringRedisTemplate stringRedisTemplate) {
        this.userMapper = userMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @GetMapping("/hello")
    public String hello() {

        return "Hello, Spring Boot";
    }

    @GetMapping("/users")
    public List<User> getUsers() {
        return userMapper.findAll();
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
