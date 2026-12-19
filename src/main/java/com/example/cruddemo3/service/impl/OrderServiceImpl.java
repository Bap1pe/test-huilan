package com.example.cruddemo3.service.impl;

import com.example.cruddemo3.common.BusinessException;
import com.example.cruddemo3.common.ErrorCode;
import com.example.cruddemo3.dto.OrderCreateRequest;
import com.example.cruddemo3.entity.Goods;
import com.example.cruddemo3.entity.Order;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.mapper.GoodsMapper;
import com.example.cruddemo3.mapper.OrderMapper;
import com.example.cruddemo3.mapper.UserMapper;
import com.example.cruddemo3.service.OrderService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    @Transactional
    public Order create(String username, OrderCreateRequest request) {
        User buyer = userMapper.findByUsername(username);
        if (buyer == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + username);
        }
        Goods goods = goodsMapper.findDetailById(request.getGoodsId());
        if (goods == null) {
            throw new BusinessException(ErrorCode.GOODS_NOT_FOUND, "商品不存在：" + request.getGoodsId());
        }
        if (goods.getStatus() != Goods.STATUS_ON_SALE) {
            throw new BusinessException(ErrorCode.GOODS_NOT_ON_SALE, "商品已售出或已下架，无法购买");
        }
        if (buyer.getId().equals(goods.getUserId())) {
            throw new BusinessException(ErrorCode.CANNOT_BUY_OWN_GOODS, "不能购买自己发布的商品");
        }

        // 抢占商品：条件更新 status 0 -> 1，靠数据库行锁保证并发下只有一个买家能成功。
        // 放在插订单之前，抢不到就不用白插一条订单；若后续插入失败，事务回滚会把状态还原。
        int affected = goodsMapper.markSold(goods.getId());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.GOODS_NOT_ON_SALE, "商品已被他人购买，请刷新后重试");
        }

        Order order = new Order();
        order.setBuyerId(buyer.getId());
        order.setGoodsId(goods.getId());
        order.setAmount(goods.getPrice());
        order.setRemark(request.getRemark());
        orderMapper.insert(order);

        return order;
    }

    @Override
    public List<Order> listMyOrders(String username) {
        User buyer = userMapper.findByUsername(username);
        if (buyer == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + username);
        }
        return orderMapper.findByBuyerId(buyer.getId());
    }
}
