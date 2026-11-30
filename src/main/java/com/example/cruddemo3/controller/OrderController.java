package com.example.cruddemo3.controller;

import com.example.cruddemo3.common.Result;
import com.example.cruddemo3.dto.OrderCreateRequest;
import com.example.cruddemo3.entity.Order;
import com.example.cruddemo3.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "订单管理", description = "下单购买与我的订单")
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "下单购买商品", description = "需登录；商品须为在售且不能是本人发布；成功后商品置为已售")
    @PostMapping
    public Result<Order> create(@RequestAttribute("currentUsername") String username,
                                @Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(username, request));
    }

    @Operation(summary = "我的订单", description = "需登录，返回当前用户的购买记录（含商品信息）")
    @GetMapping("/me")
    public Result<List<Order>> myOrders(@RequestAttribute("currentUsername") String username) {
        return Result.success(orderService.listMyOrders(username));
    }
}
