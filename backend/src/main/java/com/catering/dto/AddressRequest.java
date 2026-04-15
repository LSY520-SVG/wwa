package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank
    private String addressLine;
    private String contactName;
    private String contactPhone;
    private Integer isDefault;
}
