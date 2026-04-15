package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cart_item")
public class CartItem extends BaseEntity {
    private Long userId;
    private Long storeId;
    private String itemType;
    private Long itemId;
    private Integer quantity;
}
