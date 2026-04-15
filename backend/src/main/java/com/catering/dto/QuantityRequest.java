package com.catering.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuantityRequest {
    @NotNull
    @Min(1)
    private Integer quantity;
}
