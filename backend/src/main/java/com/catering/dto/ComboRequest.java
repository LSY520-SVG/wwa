package com.catering.dto;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComboRequest {
    @NotNull
    private Long storeId;
    @NotBlank
    private String name;
    @NotBlank
    private String comboType;
    private Integer personCount;
    @NotNull
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer soldCount;
    private String imageUrl;
    private String description;
    private String status;
}
