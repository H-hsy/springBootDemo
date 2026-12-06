package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户 CRUD REST 接口。
 * 注意：/users/** 已被 JwtInterceptor 保护，调用需带 Bearer Token。
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping
    public List<User> list() {
        return userMapper.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable Long id) {
        User user = userMapper.findById(id);
        return user == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody User user) {
        userMapper.insert(user);
        // 重新查询一次，把数据库生成的 create_time 也返回给客户端
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.findById(user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @Valid @RequestBody User user) {
        if (userMapper.findById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        user.setId(id);
        userMapper.updateById(user);
        return ResponseEntity.ok(userMapper.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (userMapper.findById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        userMapper.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
