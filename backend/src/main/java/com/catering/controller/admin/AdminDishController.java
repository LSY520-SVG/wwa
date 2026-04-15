package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.DishRequest;
import com.catering.dto.PageResponse;
import com.catering.entity.Dish;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.DishService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.math.BigDecimal;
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
@RequestMapping("/api/admin/dishes")
public class AdminDishController {
    private final DishService dishService;
    private final UserService userService;

    public AdminDishController(DishService dishService, UserService userService) {
        this.dishService = dishService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Dish>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        User currentUser = getCurrentUser();
        Long resolvedStoreId = resolveStoreId(storeId, currentUser);

        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        if (resolvedStoreId != null) {
            wrapper.eq(Dish::getStoreId, resolvedStoreId);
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
        wrapper.orderByDesc(Dish::getUpdatedAt);
        Page<Dish> result = dishService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping
    public ApiResponse<Dish> create(@Valid @RequestBody DishRequest request) {
        User currentUser = getCurrentUser();
        Long targetStoreId = resolveStoreId(request.getStoreId(), currentUser);
        if (targetStoreId == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无门店访问权限");
        }
        Dish dish = new Dish();
        dish.setStoreId(targetStoreId);
        dish.setName(request.getName());
        dish.setCategoryId(request.getCategoryId());
        dish.setFlavor(request.getFlavor());
        dish.setUnit(request.getUnit());
        dish.setPrice(request.getPrice());
        dish.setStock(request.getStock() == null ? 0 : request.getStock());
        dish.setSoldCount(0);
        dish.setDiscount(request.getDiscount() == null ? BigDecimal.ONE : request.getDiscount());
        dish.setImageUrl(request.getImageUrl());
        dish.setDescription(request.getDescription());
        dish.setRecommendFlag(request.getRecommendFlag() == null ? 0 : request.getRecommendFlag());
        dish.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        dish.setStatus(request.getStatus() == null ? "ON_SALE" : request.getStatus());
        dishService.save(dish);
        return ApiResponse.ok(dish);
    }

    @PutMapping("/{id}")
    public ApiResponse<Dish> update(@PathVariable Long id, @Valid @RequestBody DishRequest request) {
        User currentUser = getCurrentUser();
        Dish dish = dishService.getById(id);
        if (dish == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "菜品不存在");
        }
        if (!isAdmin(currentUser) && !safeEquals(dish.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店菜品");
        }
        Long targetStoreId = resolveStoreId(request.getStoreId(), currentUser);
        if (targetStoreId != null) {
            dish.setStoreId(targetStoreId);
        }
        dish.setName(request.getName());
        dish.setCategoryId(request.getCategoryId());
        dish.setFlavor(request.getFlavor());
        dish.setUnit(request.getUnit());
        dish.setPrice(request.getPrice());
        if (request.getStock() != null) {
            dish.setStock(request.getStock());
        }
        if (request.getDiscount() != null) {
            dish.setDiscount(request.getDiscount());
        }
        dish.setImageUrl(request.getImageUrl());
        dish.setDescription(request.getDescription());
        if (request.getRecommendFlag() != null) {
            dish.setRecommendFlag(request.getRecommendFlag());
        }
        if (request.getSortOrder() != null) {
            dish.setSortOrder(request.getSortOrder());
        }
        if (request.getStatus() != null) {
            dish.setStatus(request.getStatus());
        }
        dishService.updateById(dish);
        return ApiResponse.ok(dish);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Dish dish = dishService.getById(id);
        if (dish != null && !isAdmin(currentUser) && !safeEquals(dish.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店菜品");
        }
        dishService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }

    private Long resolveStoreId(Long storeId, User currentUser) {
        if (isAdmin(currentUser)) {
            return storeId == null ? 1001L : storeId;
        }
        Long currentStoreId = currentUser == null ? null : currentUser.getStoreId();
        if (currentStoreId == null) {
            return null;
        }
        return currentStoreId;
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
