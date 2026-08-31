package com.example.lab.config;

import com.example.lab.entity.User;
import com.example.lab.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化默认账号（密码均为 123456，BCrypt 加密写入）
 * 前提：已先执行 db/lebms.sql 建库建表并写入角色数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfAbsent("admin", "系统管理员", 3L);
        createIfAbsent("labadmin", "实验室管理员", 2L);
        createIfAbsent("student", "张三", 1L);
    }

    private void createIfAbsent(String username, String realName, Long roleId) {
        if (userMapper.countByUsername(username) == 0) {
            User u = new User();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode("123456"));
            u.setRealName(realName);
            u.setRoleId(roleId);
            userMapper.insert(u);
        }
    }
}
