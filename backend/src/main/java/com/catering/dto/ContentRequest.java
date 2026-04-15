package com.catering.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ContentRequest {
    @NotBlank
    private String type;
    @NotBlank
    private String title;
    private String imageUrl;
    private String content;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer sortOrder;
    private String status;
}
