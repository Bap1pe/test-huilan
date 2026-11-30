package com.example.cruddemo3.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "下单请求")
public class OrderCreateRequest {

    @Schema(description = "商品ID")
    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    @Schema(description = "买家备注")
    @Size(max = 200, message = "备注长度不能超过200")
    private String remark;

    public Long getGoodsId() { return goodsId; }
    public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
