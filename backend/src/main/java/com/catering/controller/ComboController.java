package com.catering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.dto.PageResponse;
import com.catering.entity.Combo;
import com.catering.entity.ComboItem;
import com.catering.service.ComboItemService;
import com.catering.service.ComboService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/combos")
public class ComboController {
    private final ComboService comboService;
    private final ComboItemService comboItemService;

    public ComboController(ComboService comboService, ComboItemService comboItemService) {
        this.comboService = comboService;
        this.comboItemService = comboItemService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Combo>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        LambdaQueryWrapper<Combo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Combo::getStatus, "ON_SALE");
        if (storeId != null) {
            wrapper.eq(Combo::getStoreId, storeId);
        }
        wrapper.orderByDesc(Combo::getUpdatedAt);
        Page<Combo> result = comboService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Combo> detail(@PathVariable Long id) {
        return ApiResponse.ok(comboService.getById(id));
    }

    @GetMapping("/{id}/items")
    public ApiResponse<List<ComboItem>> items(@PathVariable Long id) {
        List<ComboItem> items = comboItemService.list(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<ComboItem>lambdaQuery()
                        .eq(ComboItem::getComboId, id));
        return ApiResponse.ok(items);
    }
}
