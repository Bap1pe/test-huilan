package com.example.cruddemo3.service.impl;

import com.example.cruddemo3.common.BusinessException;
import com.example.cruddemo3.common.ErrorCode;
import com.example.cruddemo3.dto.UserCreateRequest;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.mapper.UserMapper;
import com.example.cruddemo3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(UserCreateRequest request) {
        if (userMapper.countByUsername(request.getUsername()) > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "用户名已存在：" + request.getUsername());
        }
        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone().trim());
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username.trim());
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED, "用户名或密码错误");
        }
        return user;
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User findById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + id);
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public void updatePhone(Long userId, String phone) {
        if (userMapper.countByPhoneExcludeId(phone, userId) > 0) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS, "该手机号已被其他用户绑定");
        }
        if (userMapper.updatePhone(userId, phone) == 0) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + userId);
        }
    }
}
