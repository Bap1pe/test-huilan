package com.example.cruddemo3.mapper;

import com.example.cruddemo3.entity.Order;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单 Mapper：接口设计与 SQL 实现分离，SQL 见 resources/mapper/OrderMapper.xml
 */
@Mapper
public interface OrderMapper {

    int insert(Order order);

    /** 按买家查询订单（关联商品，resultMap 映射） */
    List<Order> findByBuyerId(@Param("buyerId") Long buyerId);
}
