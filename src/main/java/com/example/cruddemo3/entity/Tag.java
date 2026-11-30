package com.example.cruddemo3.entity;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 标签实体，与 t_tag 表字段一一对应。
 */
@Schema(description = "商品标签实体")
public class Tag {

    @Schema(description = "标签ID")
    private Long id;

    @Schema(description = "标签名称")
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
