package com.catering.dto;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {
    @NotNull
    private Long storeId;
    @NotBlank
    private String diningType;
    private String note;

    @Valid
    @NotEmpty
    private List<OrderItemRequest> items;
}
