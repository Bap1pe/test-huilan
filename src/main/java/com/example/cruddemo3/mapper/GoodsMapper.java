package com.example.cruddemo3.mapper;

import com.example.cruddemo3.dto.GoodsQueryRequest;
import com.example.cruddemo3.entity.Goods;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品 Mapper：接口设计与 SQL 实现分离，SQL 见 resources/mapper/GoodsMapper.xml
 */
@Mapper
public interface GoodsMapper {

    /** 商品详情（关联卖家 + 标签，resultMap 复杂结果集映射） */
    Goods findDetailById(@Param("id") Long id);

    /** 分页 + 动态条件筛选（LIMIT 与 count 由 PageHelper 插件自动完成，SQL 里不写） */
    List<Goods> selectPage(GoodsQueryRequest query);

    int insert(Goods goods);

    int update(Goods goods);

    /**
     * 抢占商品：仅当商品仍在售（status = 0）时才更新为已售（status = 1）。
     * 并发下单时依靠数据库行锁，只有一个事务能更新成功，返回 1；其余返回 0。
     */
    int markSold(@Param("id") Long id);

    int delete(@Param("id") Long id);
}
