package com.example.cruddemo3.controller;

import com.example.cruddemo3.common.Result;
import com.example.cruddemo3.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 标签接口：返回类型为实体类，用全限定名引用以避免与 Swagger 的 @Tag 注解重名。
 */
@Tag(name = "标签管理", description = "商品标签列表")
@RestController
@RequestMapping("/api/v1/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @Operation(summary = "标签列表")
    @GetMapping
    public Result<List<com.example.cruddemo3.entity.Tag>> list() {
        return Result.success(tagService.listAll());
    }
}
