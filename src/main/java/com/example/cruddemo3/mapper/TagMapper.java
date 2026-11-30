package com.example.cruddemo3.mapper;

import com.example.cruddemo3.entity.Tag;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 标签 Mapper：接口设计与 SQL 实现分离，SQL 见 resources/mapper/TagMapper.xml
 */
@Mapper
public interface TagMapper {

    List<Tag> findAll();

    Tag findByName(@Param("name") String name);

    int insert(Tag tag);

    /** 重建商品与标签的关联（多对多） */
    int deleteByGoodsId(@Param("goodsId") Long goodsId);

    int insertGoodsTag(@Param("goodsId") Long goodsId, @Param("tagId") Long tagId);
}
