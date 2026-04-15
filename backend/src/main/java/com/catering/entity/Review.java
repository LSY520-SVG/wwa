package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("review")
public class Review extends BaseEntity {
    private Long userId;
    private Long orderId;
    private Long storeId;
    private String itemType;
    private Long itemId;
    private BigDecimal rating;
    private String content;
    private String imageUrls;
    private String replyContent;
    private String replyImageUrls;
    private LocalDateTime replyAt;
    private String status;
}
