package com.catering.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComboItemRequest {
    @NotNull
    private Long dishId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
