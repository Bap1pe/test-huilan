package com.example.cruddemo3.service;

import com.example.cruddemo3.dto.GoodsQueryRequest;
import com.example.cruddemo3.dto.GoodsSaveRequest;
import com.example.cruddemo3.dto.PageResult;
import com.example.cruddemo3.entity.Goods;

public interface GoodsService {

    /** 分页 + 动态条件筛选 */
    PageResult<Goods> page(GoodsQueryRequest query);

    /** 商品详情（含卖家与标签） */
    Goods findById(Long id);

    /** 发布商品（挂到当前登录用户名下） */
    Goods create(String username, GoodsSaveRequest request);

    /** 更新商品（仅卖家本人可操作） */
    void update(String username, Long goodsId, GoodsSaveRequest request);

    /** 删除商品（仅卖家本人可操作，含级联清理标签关联） */
    void delete(String username, Long goodsId);
}
