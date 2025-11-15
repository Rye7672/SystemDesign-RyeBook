package com.example.quickbite.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String phone;
    private String address;

    // 添加角色字段
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.ROLE_USER; // 默认角色为普通用户

    private LocalDateTime createTime = LocalDateTime.now();

    // 定义角色枚举
    public enum UserRole {
        ROLE_ADMIN,
        ROLE_USER
    }
}