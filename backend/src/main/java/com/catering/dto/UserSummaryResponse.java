package com.catering.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSummaryResponse {
    private Long id;
    private String username;
    private String role;
    private Long storeId;
    private String nickname;
    private String phone;
    private String email;
    private String status;
    private LocalDateTime createdAt;
}
