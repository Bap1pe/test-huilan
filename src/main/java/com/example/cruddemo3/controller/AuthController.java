package com.example.cruddemo3.controller;

import com.example.cruddemo3.common.Result;
import com.example.cruddemo3.dto.LoginRequest;
import com.example.cruddemo3.dto.LoginResponse;
import com.example.cruddemo3.dto.UserCreateRequest;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.security.JwtUtil;
import com.example.cruddemo3.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证管理", description = "注册与登录（无需 Token）")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.access-expiration-ms}")
    private long expirationMs;

    @Operation(summary = "注册用户", description = "手机号使用 @Phone 注解校验：11 位，13/14/15/17/18/19 开头")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody UserCreateRequest request) {
        return Result.success(userService.register(request));
    }

    @Operation(summary = "登录", description = "登录成功返回 JWT Token，前端请求在 Header 携带 Authorization: Bearer <token>")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());
        String token = jwtUtil.generateToken(user.getUsername());
        return Result.success(new LoginResponse(token, user.getUsername(), expirationMs));
    }
}
