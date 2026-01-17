package com.demo.jwt.auth.mapper;

import com.demo.jwt.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    /**
     * 根据用户名查询用户信息
     * @param admin
     * @return
     */
    User findByUsername(String admin);

    /**
     * 添加用户信息
     * @param admin
     */
    void insert(User admin);
}
