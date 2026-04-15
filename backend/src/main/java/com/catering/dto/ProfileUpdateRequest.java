package com.catering.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private String username;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String email;
    private String defaultAddress;
}
