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

    /** 分页 + 动态条件筛选 */
    List<Goods> selectPage(GoodsQueryRequest query);

    /** 分页总数 */
    long countPage(GoodsQueryRequest query);

    int insert(Goods goods);

    int update(Goods goods);

    int delete(@Param("id") Long id);
}
