package com.example.cruddemo3.dto;

import com.example.cruddemo3.validation.Phone;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 注册请求：演示 @Phone 注解作用于字段，使用默认提示“手机号格式不正确”。
 */
@Schema(description = "用户注册请求")
public class UserCreateRequest {

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50")
    private String username;

    @Schema(description = "密码（6-32位）")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度须为6-32位")
    private String password;

    @Schema(description = "手机号（11位，13/14/15/17/18/19开头）")
    @NotBlank(message = "手机号不能为空")
    @Phone
    private String phone;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
