package com.example.demo.entity;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class User {

    private Long id;

    @NotBlank(message = "username 不能为空")
    private String username;

    @Email(message = "email 格式不正确")
    private String email;

    private LocalDateTime createTime;

}
