package com.example.cruddemo3.service.impl;

import com.example.cruddemo3.common.BusinessException;
import com.example.cruddemo3.common.ErrorCode;
import com.example.cruddemo3.dto.GoodsQueryRequest;
import com.example.cruddemo3.dto.GoodsSaveRequest;
import com.example.cruddemo3.dto.PageResult;
import com.example.cruddemo3.entity.Goods;
import com.example.cruddemo3.entity.Tag;
import com.example.cruddemo3.entity.User;
import com.example.cruddemo3.mapper.GoodsMapper;
import com.example.cruddemo3.mapper.TagMapper;
import com.example.cruddemo3.mapper.UserMapper;
import com.example.cruddemo3.service.GoodsService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TagMapper tagMapper;

    @Override
    public PageResult<Goods> page(GoodsQueryRequest query) {
        // 1. 规整分页参数：页码最小 1，每页条数默认 10、上限 100
        int pageNum = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int pageSize = query.getSize() == null || query.getSize() < 1 ? 10 : Math.min(query.getSize(), 100);

        // 2. 开启分页：PageHelper 把参数放进 ThreadLocal，拦截器随后自动改写 SQL
        PageHelper.startPage(pageNum, pageSize);

        // 3. 紧挨着执行查询，PageHelper 会自动补 LIMIT 并先跑一条 count
        List<Goods> list = goodsMapper.selectPage(query);

        // 4. 从 Page 里取总数和实际页码（reasonable=true 时页码可能被插件修正）
        PageInfo<Goods> pageInfo = new PageInfo<>(list);
        return new PageResult<>(list, pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }

    @Override
    public Goods findById(Long id) {
        Goods goods = goodsMapper.findDetailById(id);
        if (goods == null) {
            throw new BusinessException(ErrorCode.GOODS_NOT_FOUND, "商品不存在：" + id);
        }
        return goods;
    }

    @Override
    @Transactional
    public Goods create(String username, GoodsSaveRequest request) {
        User seller = userMapper.findByUsername(username);
        if (seller == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + username);
        }
        Goods goods = new Goods();
        goods.setUserId(seller.getId());
        goods.setTitle(request.getTitle().trim());
        goods.setDescription(request.getDescription());
        goods.setPrice(request.getPrice());
        goods.setStatus(Goods.STATUS_ON_SALE);
        goodsMapper.insert(goods);
        bindTags(goods.getId(), request.getTagNames());
        return findById(goods.getId());
    }

    @Override
    @Transactional
    public void update(String username, Long goodsId, GoodsSaveRequest request) {
        Goods exists = requireOwned(username, goodsId);
        exists.setTitle(request.getTitle().trim());
        exists.setDescription(request.getDescription());
        exists.setPrice(request.getPrice());
        goodsMapper.update(exists);
        // 重建商品-标签关联（多对多）
        tagMapper.deleteByGoodsId(goodsId);
        bindTags(goodsId, request.getTagNames());
    }

    @Override
    @Transactional
    public void delete(String username, Long goodsId) {
        requireOwned(username, goodsId);
        tagMapper.deleteByGoodsId(goodsId);
        goodsMapper.delete(goodsId);
    }

    /** 校验商品存在且属于当前登录用户 */
    private Goods requireOwned(String username, Long goodsId) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在：" + username);
        }
        Goods goods = goodsMapper.findDetailById(goodsId);
        if (goods == null) {
            throw new BusinessException(ErrorCode.GOODS_NOT_FOUND, "商品不存在：" + goodsId);
        }
        if (!user.getId().equals(goods.getUserId())) {
            throw new BusinessException(ErrorCode.GOODS_NO_PERMISSION, "无权操作他人发布的商品");
        }
        return goods;
    }

    /** 根据名称绑定标签，不存在的自动创建 */
    private void bindTags(Long goodsId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }
        for (String name : tagNames) {
            if (name == null || name.isBlank()) {
                continue;
            }
            String trimmed = name.trim();
            Tag tag = tagMapper.findByName(trimmed);
            if (tag == null) {
                tag = new Tag();
                tag.setName(trimmed);
                tagMapper.insert(tag);
            }
            tagMapper.insertGoodsTag(goodsId, tag.getId());
        }
    }
}
