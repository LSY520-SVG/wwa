package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combo_item")
public class ComboItem extends BaseEntity {
    private Long comboId;
    private Long dishId;
    private Integer quantity;
}
