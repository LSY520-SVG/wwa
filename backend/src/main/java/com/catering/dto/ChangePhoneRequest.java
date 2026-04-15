package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePhoneRequest {
    @NotBlank
    private String phone;
    @NotBlank
    private String code;
}
