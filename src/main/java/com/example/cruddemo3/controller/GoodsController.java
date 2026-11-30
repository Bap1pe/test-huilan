package com.example.cruddemo3.controller;

import com.example.cruddemo3.common.Result;
import com.example.cruddemo3.dto.GoodsQueryRequest;
import com.example.cruddemo3.dto.GoodsSaveRequest;
import com.example.cruddemo3.dto.PageResult;
import com.example.cruddemo3.entity.Goods;
import com.example.cruddemo3.service.GoodsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品接口：RESTful 风格。
 * GET 可游客访问；POST / PUT / DELETE 需在 Header 携带 Authorization: Bearer <token>。
 */
@Tag(name = "商品管理", description = "商品的查询、发布、更新、删除")
@RestController
@RequestMapping("/api/v1/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @Operation(summary = "分页查询商品", description = "支持关键字、状态、价格区间筛选与分页")
    @GetMapping
    public Result<PageResult<Goods>> page(@ModelAttribute GoodsQueryRequest query) {
        return Result.success(goodsService.page(query));
    }

    @Operation(summary = "商品详情", description = "返回商品及卖家、标签信息（resultMap 复杂结果集映射）")
    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        return Result.success(goodsService.findById(id));
    }

    @Operation(summary = "发布商品", description = "需登录，商品挂到当前登录用户名下")
    @PostMapping
    public Result<Goods> create(@RequestAttribute("currentUsername") String username,
                                @Valid @RequestBody GoodsSaveRequest request) {
        return Result.success(goodsService.create(username, request));
    }

    @Operation(summary = "更新商品", description = "需登录，仅卖家本人可操作")
    @PutMapping("/{id}")
    public Result<Void> update(@RequestAttribute("currentUsername") String username,
                               @PathVariable Long id,
                               @Valid @RequestBody GoodsSaveRequest request) {
        goodsService.update(username, id, request);
        return Result.success();
    }

    @Operation(summary = "删除商品", description = "需登录，仅卖家本人可操作，同时清理标签关联")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("currentUsername") String username,
                               @PathVariable Long id) {
        goodsService.delete(username, id);
        return Result.success();
    }
}
