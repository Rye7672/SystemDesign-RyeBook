package com.example.quickbite;

import com.example.quickbite.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class QuickbiteApplication {

    @Autowired
    private UserService userService;

    public static void main(String[] args) {
        SpringApplication.run(QuickbiteApplication.class, args);
    }

    // 使用事件监听器，确保在应用完全启动后再初始化
    @EventListener(ContextRefreshedEvent.class)
    public void onApplicationEvent(ContextRefreshedEvent event) {
        try {
            System.out.println("🚀 应用启动完成，开始初始化管理员...");
            userService.initAdminUser();
            System.out.println("✅ 管理员初始化完成");
        } catch (Exception e) {
            System.err.println("❌ 管理员初始化失败，但应用继续运行: " + e.getMessage());
        }
    }
}