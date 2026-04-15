package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.CartItemRequest;
import com.catering.dto.QuantityRequest;
import com.catering.entity.CartItem;
import com.catering.entity.Combo;
import com.catering.entity.Dish;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.CartItemService;
import com.catering.service.ComboService;
import com.catering.service.DishService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.List;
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
@RequestMapping("/api/cart")
public class CartController {
    private final CartItemService cartItemService;
    private final UserService userService;
    private final DishService dishService;
    private final ComboService comboService;

    public CartController(
            CartItemService cartItemService,
            UserService userService,
            DishService dishService,
            ComboService comboService) {
        this.cartItemService = cartItemService;
        this.userService = userService;
        this.dishService = dishService;
        this.comboService = comboService;
    }

    @GetMapping
    public ApiResponse<List<CartItem>> list(@RequestParam(required = false) Long storeId) {
        User user = getCurrentUser();
        List<CartItem> items = cartItemService.list(
                Wrappers.<CartItem>lambdaQuery()
                        .eq(CartItem::getUserId, user.getId())
                        .eq(storeId != null, CartItem::getStoreId, storeId));
        return ApiResponse.ok(items);
    }

    @PostMapping
    public ApiResponse<CartItem> add(@Valid @RequestBody CartItemRequest request) {
        User user = getCurrentUser();
        String itemType = request.getItemType().toUpperCase();
        Long storeId = request.getStoreId();
        validateItemBelongsToStore(itemType, request.getItemId(), storeId);

        CartItem existing = cartItemService.getOne(
                Wrappers.<CartItem>lambdaQuery()
                        .eq(CartItem::getUserId, user.getId())
                        .eq(CartItem::getStoreId, storeId)
                        .eq(CartItem::getItemType, itemType)
                        .eq(CartItem::getItemId, request.getItemId()));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            cartItemService.updateById(existing);
            return ApiResponse.ok(existing);
        }

        CartItem cartItem = new CartItem();
        cartItem.setUserId(user.getId());
        cartItem.setStoreId(storeId);
        cartItem.setItemType(itemType);
        cartItem.setItemId(request.getItemId());
        cartItem.setQuantity(request.getQuantity());
        cartItemService.save(cartItem);
        return ApiResponse.ok(cartItem);
    }

    @PutMapping("/{id}")
    public ApiResponse<CartItem> update(@PathVariable Long id, @Valid @RequestBody QuantityRequest request) {
        User user = getCurrentUser();
        CartItem item = cartItemService.getById(id);
        if (item == null || !item.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "购物车项不存在");
        }
        item.setQuantity(request.getQuantity());
        cartItemService.updateById(item);
        return ApiResponse.ok(item);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User user = getCurrentUser();
        CartItem item = cartItemService.getById(id);
        if (item == null || !item.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "购物车项不存在");
        }
        cartItemService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }

    @DeleteMapping
    public ApiResponse<Void> clear(@RequestParam(required = false) Long storeId) {
        User user = getCurrentUser();
        cartItemService.remove(
                Wrappers.<CartItem>lambdaQuery()
                        .eq(CartItem::getUserId, user.getId())
                        .eq(storeId != null, CartItem::getStoreId, storeId));
        return ApiResponse.ok("清空成功", null);
    }

    private void validateItemBelongsToStore(String itemType, Long itemId, Long storeId) {
        if (!"DISH".equals(itemType) && !"COMBO".equals(itemType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "商品类型不合法");
        }
        if ("DISH".equals(itemType)) {
            Dish dish = dishService.getById(itemId);
            if (dish == null || !storeId.equals(dish.getStoreId())) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "该菜品不属于当前门店");
            }
            return;
        }
        Combo combo = comboService.getById(itemId);
        if (combo == null || !storeId.equals(combo.getStoreId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "该套餐不属于当前门店");
        }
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
