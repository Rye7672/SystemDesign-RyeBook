package com.example.quickbite.service;

import com.example.quickbite.entity.User;
import com.example.quickbite.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 添加这个注解确保事务管理
    @Transactional
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        // 设置系统自带管理员账号
        if ("黑麦".equals(user.getUsername())) {
            user.setRole(User.UserRole.ROLE_ADMIN);
        } else {
            user.setRole(User.UserRole.ROLE_USER);
        }

        return userRepository.save(user);
    }

    public User login(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user.get();
        }
        throw new RuntimeException("用户名或密码错误");
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // 修复初始化方法
    @Transactional
    public void initAdminUser() {
        try {
            // 添加延迟，确保数据库完全初始化
            Thread.sleep(1000);

            if (!userRepository.existsByUsername("黑麦")) {
                User admin = new User();
                admin.setUsername("黑麦");
                admin.setPassword("7672");
                admin.setRole(User.UserRole.ROLE_ADMIN);
                admin.setPhone("系统管理员");
                admin.setAddress("系统内置账号");
                userRepository.save(admin);
                System.out.println("✅ 系统管理员账号 '黑麦' 已创建");
            } else {
                System.out.println("✅ 管理员账号已存在");
            }
        } catch (Exception e) {
            System.err.println("⚠️ 管理员初始化失败（可忽略）: " + e.getMessage());
        }
    }
}