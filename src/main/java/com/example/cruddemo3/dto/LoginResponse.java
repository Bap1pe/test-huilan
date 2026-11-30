package com.example.cruddemo3.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "登录响应：JWT 令牌信息")
public class LoginResponse {

    @Schema(description = "JWT Token，前端请求放在 Authorization: Bearer <token>")
    private String token;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "Token 有效期（毫秒）")
    private long expiresInMs;

    public LoginResponse(String token, String username, long expiresInMs) {
        this.token = token;
        this.username = username;
        this.expiresInMs = expiresInMs;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public long getExpiresInMs() { return expiresInMs; }
    public void setExpiresInMs(long expiresInMs) { this.expiresInMs = expiresInMs; }
}
