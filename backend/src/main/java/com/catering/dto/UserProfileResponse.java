package com.catering.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String username;
    private String role;
    private Long storeId;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String email;
    private String defaultAddress;
    private String status;
}
