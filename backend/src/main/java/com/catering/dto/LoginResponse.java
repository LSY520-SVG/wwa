package com.catering.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Long userId;
    private String role;
    private Long storeId;
    private String username;
    private String nickname;
    private String avatarUrl;
}
