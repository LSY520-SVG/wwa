package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank
    private String phone;
    @NotBlank
    private String code;
    @NotBlank
    private String newPassword;
}
