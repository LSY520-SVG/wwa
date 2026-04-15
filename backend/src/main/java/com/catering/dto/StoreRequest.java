package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StoreRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String address;
    private String phone;
    private String openHours;
    private String status;
}
