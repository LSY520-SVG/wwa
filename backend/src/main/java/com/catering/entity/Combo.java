package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combo")
public class Combo extends BaseEntity {
    private Long storeId;
    private String name;
    private String comboType;
    private Integer personCount;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer soldCount;
    private String imageUrl;
    private String description;
    private String status;
}
