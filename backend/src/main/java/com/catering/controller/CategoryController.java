package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.entity.Category;
import com.catering.service.CategoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<Category>> list() {
        List<Category> categories = categoryService.list(
                Wrappers.<Category>lambdaQuery()
                        .eq(Category::getStatus, "ACTIVE")
                        .orderByAsc(Category::getSortOrder));
        return ApiResponse.ok(categories);
    }
}
