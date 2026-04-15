package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.PageResponse;
import com.catering.dto.StatusUpdateRequest;
import com.catering.entity.Order;
import com.catering.entity.OrderItem;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.OrderItemService;
import com.catering.service.OrderService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {
    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final UserService userService;

    public AdminOrderController(
            OrderService orderService,
            OrderItemService orderItemService,
            UserService userService) {
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Order>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        User currentUser = getCurrentUser();
        Long resolvedStoreId = resolveStoreId(storeId, currentUser);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (resolvedStoreId != null) {
            wrapper.eq(Order::getStoreId, resolvedStoreId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        ensureSameStore(order, currentUser);
        List<OrderItem> items = orderItemService.list(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        Map<String, Object> payload = new HashMap<>();
        payload.put("order", order);
        payload.put("items", items);
        return ApiResponse.ok(payload);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Order> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        User currentUser = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        ensureSameStore(order, currentUser);
        Order updated = orderService.updateStatus(id, request.getStatus());
        return ApiResponse.ok(updated);
    }

    private void ensureSameStore(Order order, User currentUser) {
        if (order == null) {
            return;
        }
        if (!isAdmin(currentUser) && !safeEquals(order.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店订单");
        }
    }

    private Long resolveStoreId(Long storeId, User currentUser) {
        if (isAdmin(currentUser)) {
            return storeId;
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
