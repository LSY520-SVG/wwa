package com.catering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catering.common.ApiResponse;
import com.catering.entity.Content;
import com.catering.service.ContentService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
public class ContentController {
    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ApiResponse<List<Content>> list(@RequestParam(required = false) String type) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Content> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Content::getStatus, "ACTIVE");
        if (type != null && !type.isBlank()) {
            wrapper.eq(Content::getType, type);
        }
        wrapper.and(w -> w.isNull(Content::getStartAt).or().le(Content::getStartAt, now))
               .and(w -> w.isNull(Content::getEndAt).or().ge(Content::getEndAt, now))
               .orderByAsc(Content::getSortOrder);
        List<Content> content = contentService.list(wrapper);
        return ApiResponse.ok(content);
    }
}
