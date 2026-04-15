package com.catering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.dto.PageResponse;
import com.catering.entity.Dish;
import com.catering.service.DishService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dishes")
public class DishController {
    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Dish>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, "ON_SALE");
        if (storeId != null) {
            wrapper.eq(Dish::getStoreId, storeId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Dish::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }
        if (minPrice != null) {
            wrapper.ge(Dish::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Dish::getPrice, maxPrice);
        }
        if ("price".equalsIgnoreCase(sortBy)) {
            wrapper.orderByAsc(Dish::getPrice);
        } else if ("sold".equalsIgnoreCase(sortBy)) {
            wrapper.orderByDesc(Dish::getSoldCount);
        } else if ("new".equalsIgnoreCase(sortBy)) {
            wrapper.orderByDesc(Dish::getCreatedAt);
        }

        Page<Dish> result = dishService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/hot")
    public ApiResponse<PageResponse<Dish>> hot(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, "ON_SALE");
        if (storeId != null) {
            wrapper.eq(Dish::getStoreId, storeId);
        }
        wrapper.orderByDesc(Dish::getSoldCount);
        Page<Dish> result = dishService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/recommend")
    public ApiResponse<PageResponse<Dish>> recommend(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, "ON_SALE").eq(Dish::getRecommendFlag, 1);
        if (storeId != null) {
            wrapper.eq(Dish::getStoreId, storeId);
        }
        wrapper.orderByAsc(Dish::getSortOrder);
        Page<Dish> result = dishService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Dish> detail(@PathVariable Long id) {
        return ApiResponse.ok(dishService.getById(id));
    }
}
