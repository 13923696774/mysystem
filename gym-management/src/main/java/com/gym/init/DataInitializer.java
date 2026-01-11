package com.gym.init;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化类，用于创建默认管理员用户
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 删除旧的管理员用户
        int deleteCount = jdbcTemplate.update("DELETE FROM users WHERE username = ?", "admin");
        System.out.println("已删除旧的管理员用户，影响行数: " + deleteCount);
        
        // 创建默认管理员用户
        String encryptedPassword = passwordEncoder.encode("123456");
        System.out.println("加密后的密码: " + encryptedPassword);
        
        String sql = "INSERT INTO users (username, password, real_name, phone, role, balance, points, is_deleted) VALUES (?, ?, ?, ?, ?, 0.00, 0, 0)";
        int insertCount = jdbcTemplate.update(sql, "admin", encryptedPassword, "系统管理员", "13800138000", "ADMIN");
        System.out.println("默认管理员用户已创建，影响行数: " + insertCount);
        System.out.println("默认管理员用户已创建，用户名: admin，密码: 123456");
        
        // 更新员工用户密码
        String staffEncryptedPassword = passwordEncoder.encode("staff123");
        int staffUpdateCount = jdbcTemplate.update("UPDATE users SET password = ? WHERE username = ?", staffEncryptedPassword, "staff1");
        if (staffUpdateCount > 0) {
            System.out.println("员工用户staff1密码已更新，影响行数: " + staffUpdateCount);
            System.out.println("员工用户staff1密码已更新为: staff123");
        } else {
            System.out.println("未找到员工用户staff1，尝试创建");
            int staffInsertCount = jdbcTemplate.update(sql, "staff1", staffEncryptedPassword, "员工张三", "13800138001", "STAFF");
            System.out.println("员工用户staff1已创建，影响行数: " + staffInsertCount);
            System.out.println("员工用户staff1密码: staff123");
        }
    }
}