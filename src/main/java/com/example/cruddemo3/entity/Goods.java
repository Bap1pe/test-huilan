package com.example.cruddemo3.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品实体，属性与 t_goods 表字段一一对应；
 * seller / tags 来自关联查询（resultMap 复杂结果集映射）。
 */
@Schema(description = "商品实体")
public class Goods {

    /** 商品状态：在售 */
    public static final int STATUS_ON_SALE = 0;
    /** 商品状态：已售 */
    public static final int STATUS_SOLD = 1;
    /** 商品状态：已下架 */
    public static final int STATUS_OFF_SHELF = 2;

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "卖家用户ID")
    private Long userId;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "价格（元）")
    private BigDecimal price;

    @Schema(description = "状态：0在售 1已售 2已下架")
    private Integer status;

    @Schema(description = "发布时间")
    private LocalDateTime createdAt;

    @Schema(description = "卖家信息（关联查询）")
    private User seller;

    @Schema(description = "商品标签（多对多关联查询）")
    private List<Tag> tags;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }

    public List<Tag> getTags() { return tags; }
    public void setTags(List<Tag> tags) { this.tags = tags; }
}
