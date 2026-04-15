package com.catering.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String avatarUrl;
    private Long orderId;
    private String itemType;
    private Long itemId;
    private BigDecimal rating;
    private String content;
    private List<String> imageUrls;
    private String replyContent;
    private List<String> replyImageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime replyAt;
    private String status;
}
