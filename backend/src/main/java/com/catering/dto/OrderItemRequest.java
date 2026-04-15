package com.catering.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItemRequest {
    @NotBlank
    private String itemType;
    @NotNull
    private Long itemId;
    @NotNull
    @Min(1)
    private Integer quantity;
}
