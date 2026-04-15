package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.ComboItemRequest;
import com.catering.dto.ComboRequest;
import com.catering.dto.PageResponse;
import com.catering.entity.Combo;
import com.catering.entity.ComboItem;
import com.catering.entity.Dish;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.ComboItemService;
import com.catering.service.ComboService;
import com.catering.service.DishService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.List;
import java.util.stream.Collectors;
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
@RequestMapping("/api/admin/combos")
public class AdminComboController {
    private final ComboService comboService;
    private final ComboItemService comboItemService;
    private final DishService dishService;
    private final UserService userService;

    public AdminComboController(
            ComboService comboService,
            ComboItemService comboItemService,
            DishService dishService,
            UserService userService) {
        this.comboService = comboService;
        this.comboItemService = comboItemService;
        this.dishService = dishService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Combo>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        User currentUser = getCurrentUser();
        Long resolvedStoreId = resolveStoreId(storeId, currentUser);
        Page<Combo> result = comboService.page(
                new Page<>(page, size),
                Wrappers.<Combo>lambdaQuery()
                        .eq(resolvedStoreId != null, Combo::getStoreId, resolvedStoreId)
                        .orderByDesc(Combo::getUpdatedAt));
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping
    public ApiResponse<Combo> create(@Valid @RequestBody ComboRequest request) {
        User currentUser = getCurrentUser();
        Combo combo = new Combo();
        fillCombo(combo, request, currentUser);
        comboService.save(combo);
        return ApiResponse.ok(combo);
    }

    @PutMapping("/{id}")
    public ApiResponse<Combo> update(@PathVariable Long id, @Valid @RequestBody ComboRequest request) {
        User currentUser = getCurrentUser();
        Combo combo = comboService.getById(id);
        if (combo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "套餐不存在");
        }
        if (!isAdmin(currentUser) && !safeEquals(combo.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店套餐");
        }
        fillCombo(combo, request, currentUser);
        comboService.updateById(combo);
        return ApiResponse.ok(combo);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Combo combo = comboService.getById(id);
        if (combo != null && !isAdmin(currentUser) && !safeEquals(combo.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店套餐");
        }
        comboService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/{id}/items")
    public ApiResponse<List<ComboItem>> listItems(@PathVariable Long id) {
        Combo combo = comboService.getById(id);
        ensureSameStore(combo);
        List<ComboItem> items = comboItemService.list(
                Wrappers.<ComboItem>lambdaQuery().eq(ComboItem::getComboId, id));
        return ApiResponse.ok(items);
    }

    @PostMapping("/{id}/items")
    public ApiResponse<List<ComboItem>> replaceItems(
            @PathVariable Long id,
            @Valid @RequestBody List<ComboItemRequest> request) {
        Combo combo = comboService.getById(id);
        if (combo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "套餐不存在");
        }
        ensureSameStore(combo);
        comboItemService.remove(Wrappers.<ComboItem>lambdaQuery().eq(ComboItem::getComboId, id));
        List<ComboItem> items = request.stream().map(item -> {
            Dish dish = dishService.getById(item.getDishId());
            if (dish == null || !combo.getStoreId().equals(dish.getStoreId())) {
                throw new BusinessException(ErrorCode.CONFLICT, "套餐菜品必须属于同一家门店");
            }
            ComboItem comboItem = new ComboItem();
            comboItem.setComboId(id);
            comboItem.setDishId(item.getDishId());
            comboItem.setQuantity(item.getQuantity());
            comboItemService.save(comboItem);
            return comboItem;
        }).collect(Collectors.toList());
        return ApiResponse.ok(items);
    }

    private void fillCombo(Combo combo, ComboRequest request, User currentUser) {
        Long storeId = resolveStoreId(request.getStoreId(), currentUser);
        if (storeId == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无门店访问权限");
        }
        combo.setStoreId(storeId);
        combo.setName(request.getName());
        combo.setComboType(request.getComboType());
        combo.setPersonCount(request.getPersonCount() == null ? 1 : request.getPersonCount());
        combo.setPrice(request.getPrice());
        combo.setOriginalPrice(request.getOriginalPrice() == null ? request.getPrice() : request.getOriginalPrice());
        combo.setStock(request.getStock() == null ? 0 : request.getStock());
        combo.setSoldCount(request.getSoldCount() == null ? 0 : request.getSoldCount());
        combo.setImageUrl(request.getImageUrl());
        combo.setDescription(request.getDescription());
        combo.setStatus(request.getStatus() == null ? "ON_SALE" : request.getStatus());
    }

    private void ensureSameStore(Combo combo) {
        if (combo == null) {
            return;
        }
        User currentUser = getCurrentUser();
        if (!isAdmin(currentUser) && !safeEquals(combo.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店套餐");
        }
    }

    private Long resolveStoreId(Long storeId, User currentUser) {
        if (isAdmin(currentUser)) {
            return storeId == null ? 1001L : storeId;
        }
        return currentUser == null ? null : currentUser.getStoreId();
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private boolean safeEquals(Long a, Long b) {
        return a != null && b != null && a.equals(b);
    }

    private User getCurrentUser() {
        UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录或登录已失效");
        }
        User user = userService.getById(principal.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }
        return user;
    }
}
