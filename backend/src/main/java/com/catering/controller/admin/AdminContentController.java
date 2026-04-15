package com.catering.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.ContentRequest;
import com.catering.dto.PageResponse;
import com.catering.entity.Content;
import com.catering.service.ContentService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/content")
public class AdminContentController {
    private final ContentService contentService;

    public AdminContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Content>> list(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        Page<Content> result = contentService.page(new Page<>(page, size));
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping
    public ApiResponse<Content> create(@Valid @RequestBody ContentRequest request) {
        Content content = new Content();
        content.setType(request.getType());
        content.setTitle(request.getTitle());
        content.setImageUrl(request.getImageUrl());
        content.setContent(request.getContent());
        content.setStartAt(request.getStartAt());
        content.setEndAt(request.getEndAt());
        content.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        content.setStatus(request.getStatus() == null ? "ACTIVE" : request.getStatus());
        contentService.save(content);
        return ApiResponse.ok(content);
    }

    @PutMapping("/{id}")
    public ApiResponse<Content> update(@PathVariable Long id, @Valid @RequestBody ContentRequest request) {
        Content content = contentService.getById(id);
        if (content == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "内容不存在");
        }
        content.setType(request.getType());
        content.setTitle(request.getTitle());
        content.setImageUrl(request.getImageUrl());
        content.setContent(request.getContent());
        content.setStartAt(request.getStartAt());
        content.setEndAt(request.getEndAt());
        if (request.getSortOrder() != null) {
            content.setSortOrder(request.getSortOrder());
        }
        if (request.getStatus() != null) {
            content.setStatus(request.getStatus());
        }
        contentService.updateById(content);
        return ApiResponse.ok(content);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        contentService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }
}

