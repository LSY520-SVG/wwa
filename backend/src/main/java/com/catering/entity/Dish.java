package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dish")
public class Dish extends BaseEntity {
    private Long storeId;
    private String name;
    private Long categoryId;
    private String flavor;
    private String unit;
    private BigDecimal price;
    private Integer stock;
    private Integer soldCount;
    private BigDecimal discount;
    private String imageUrl;
    private String description;
    private Integer recommendFlag;
    private Integer sortOrder;
    private String status;
}
