package com.example.cruddemo3.controller;

import com.example.cruddemo3.common.Result;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.service.UserService;
import com.example.cruddemo3.service.impl.UserServiceImpl;
import com.example.cruddemo3.validation.Phone;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口：演示 @Phone 注解作用于方法参数（类上需 @Validated 才能触发参数级校验）。
 */
@Tag(name = "用户管理", description = "用户信息查询与手机号修改")
@RestController
@RequestMapping("/api/v1/users")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "当前登录用户信息", description = "需登录")
    @GetMapping("/me")
    public Result<User> me(@RequestAttribute("currentUsername") String username) {
        return Result.success(userService.findByUsername(username));
    }

    @Operation(summary = "用户详情", description = "需登录，按 ID 查询用户")
    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }

    @Operation(summary = "修改手机号", description = "需登录；phone 参数使用 @Phone 注解校验（作用于方法参数）")
    @PutMapping("/me/phone")
    public Result<Void> updatePhone(@RequestAttribute("currentUsername") String username,
                                    @RequestParam @NotBlank(message = "手机号不能为空") @Phone String phone) {
        User user = userService.findByUsername(username);
        userService.updatePhone(user.getId(), phone);
        return Result.success();
    }
}
