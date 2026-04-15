package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("content")
public class Content extends BaseEntity {
    private String type;
    private String title;
    private String imageUrl;
    private String content;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer sortOrder;
    private String status;
}
