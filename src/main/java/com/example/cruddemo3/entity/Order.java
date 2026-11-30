package com.example.cruddemo3.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，与 t_order 表字段一一对应；
 * buyer / goods 来自关联查询（resultMap 映射）。
 */
@Schema(description = "订单实体")
public class Order {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "买家用户ID")
    private Long buyerId;

    @Schema(description = "商品ID")
    private Long goodsId;

    @Schema(description = "成交金额")
    private BigDecimal amount;

    @Schema(description = "买家备注")
    private String remark;

    @Schema(description = "下单时间")
    private LocalDateTime createdAt;

    @Schema(description = "买家信息（关联查询）")
    private User buyer;

    @Schema(description = "商品信息（关联查询）")
    private Goods goods;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public Long getGoodsId() { return goodsId; }
    public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getBuyer() { return buyer; }
    public void setBuyer(User buyer) { this.buyer = buyer; }

    public Goods getGoods() { return goods; }
    public void setGoods(Goods goods) { this.goods = goods; }
}
