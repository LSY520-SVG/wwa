package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank
    private String name;
    private Integer sortOrder;
    private String status;
}
