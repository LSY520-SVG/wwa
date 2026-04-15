package com.catering.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String phone;

    @NotBlank
    private String code;

    @NotBlank
    @Size(min = 8, max = 100)
    private String newPassword;
}
