package com.demo.jwt.auth.service.impl;

import com.demo.jwt.auth.entity.User;
import com.demo.jwt.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User userInfo = userMapper.findByUsername(username);
        if (userInfo == null) {
            throw new UsernameNotFoundException("User not found with userName: " + username);
        }

        return new org.springframework.security.core.userdetails.User(
                username,
                userInfo.getPassword(),
                userInfo.getEnabled(),
                true,
                true,
                true,
                Arrays.stream(userInfo.getRole() != null ? userInfo.getRole().split(",") : new String[]{"ROLE_USER"})
                        .map(String::trim)
                        .filter(role -> !role.isBlank())
                        .map(SimpleGrantedAuthority::new)
                        .toList()
        );
    }
}
