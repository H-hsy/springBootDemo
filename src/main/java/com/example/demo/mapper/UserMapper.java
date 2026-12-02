package com.example.demo.mapper;

import com.example.demo.entity.User;

import java.util.List;

/**
 * 由 {@code @MapperScan("com.example.demo.mapper")} 扫描注册。
 * SQL 见 src/main/resources/mapper/UserMapper.xml。
 */
public interface UserMapper {

    List<User> findAll();

}
