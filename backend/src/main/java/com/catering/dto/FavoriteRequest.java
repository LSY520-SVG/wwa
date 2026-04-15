package com.catering.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoriteRequest {
    @NotBlank
    private String itemType;
    @NotNull
    private Long itemId;
}
