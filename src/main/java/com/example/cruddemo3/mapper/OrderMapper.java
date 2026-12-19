package com.example.cruddemo3.mapper;

import com.example.cruddemo3.entity.Order;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface OrderMapper {

    int insert(Order order);

    /** 按买家查询订单（关联商品，resultMap 映射） */
    List<Order> findByBuyerId(@Param("buyerId") Long buyerId);
}
