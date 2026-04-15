package com.catering.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordCheckRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String phone;
}
