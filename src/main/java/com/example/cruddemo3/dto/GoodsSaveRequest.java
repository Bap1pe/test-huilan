package com.example.cruddemo3.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "商品新增/更新请求")
public class GoodsSaveRequest {

    @Schema(description = "商品标题")
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100")
    private String title;

    @Schema(description = "商品描述")
    @Size(max = 500, message = "描述长度不能超过500")
    private String description;

    @Schema(description = "价格（元）")
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    @Schema(description = "标签名称列表（不存在会自动创建）")
    private List<String> tagNames;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public List<String> getTagNames() { return tagNames; }
    public void setTagNames(List<String> tagNames) { this.tagNames = tagNames; }
}
