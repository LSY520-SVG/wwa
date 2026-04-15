package com.catering.dto;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DishRequest {
    @NotNull
    private Long storeId;
    @NotBlank
    private String name;
    @NotNull
    private Long categoryId;
    private String flavor;
    private String unit;
    @NotNull
    private BigDecimal price;
    private Integer stock;
    private BigDecimal discount;
    private String imageUrl;
    private String description;
    private Integer recommendFlag;
    private Integer sortOrder;
    private String status;
}
