package com.example.cruddemo3.service;

import com.example.cruddemo3.dto.UserCreateRequest;
import com.example.cruddemo3.entity.User;

public interface UserService {

    /** 注册用户（密码 BCrypt 加密后落库） */
    User register(UserCreateRequest request);

    /** 登录校验，成功返回用户（含密码哈希） */
    User login(String username, String password);

    User findByUsername(String username);

    User findById(Long id);

    /** 修改手机号 */
    void updatePhone(Long userId, String phone);
}
