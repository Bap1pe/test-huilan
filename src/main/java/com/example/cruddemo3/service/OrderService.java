package com.example.cruddemo3.service;

import com.example.cruddemo3.dto.OrderCreateRequest;
import com.example.cruddemo3.entity.Order;

import java.util.List;

public interface OrderService {

    /** 下单购买：校验商品状态、禁止购买自己的商品，成功后商品置为已售 */
    Order create(String username, OrderCreateRequest request);

    /** 我的订单（关联商品与买家信息） */
    List<Order> listMyOrders(String username);
}
