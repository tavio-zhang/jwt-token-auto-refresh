package com.demo.jwt.init;

import com.demo.jwt.auth.entity.User;
import com.demo.jwt.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInit implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // Check if admin user exists
        if (userMapper.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setEnabled(true);
            admin.setRole("ROLE_ADMIN,ROLE_USER");
            userMapper.insert(admin);
            log.info("Created default admin user: admin/admin123");
        }

        // Check if normal user exists
        if (userMapper.findByUsername("user1") == null) {
            User user = new User();
            user.setUsername("user1");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@example.com");
            user.setEnabled(true);
            user.setRole("ROLE_USER");
            userMapper.insert(user);
            log.info("Created default user: user1/user123");
        }

        // Check if disable user exists
        if (userMapper.findByUsername("user2") == null) {
            User user = new User();
            user.setUsername("user2");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@example.com");
            user.setEnabled(true);
            user.setRole("COMMON_USER");
            userMapper.insert(user);
            log.info("Created default user: user2/user123");
        }

        // Check if disable user exists
        if (userMapper.findByUsername("user3") == null) {
            User user = new User();
            user.setUsername("user3");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@example.com");
            user.setEnabled(false);
            user.setRole("COMMON_USER");
            userMapper.insert(user);
            log.info("Created default user: user2/user123");
        }
    }
}