package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.CreateOrderRequest;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final UserService userService;

    public OrderController(OrderService orderService, OrderItemService orderItemService, UserService userService) {
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.userService = userService;
    }

    @PostMapping
    public ApiResponse<Order> create(@Valid @RequestBody CreateOrderRequest request) {
        User user = getCurrentUser();
        Order order = orderService.createOrder(user.getId(), request);
        return ApiResponse.ok(order);
    }

    @GetMapping("/my")
    public ApiResponse<List<Order>> myOrders(@RequestParam(required = false) Long storeId) {
        User user = getCurrentUser();
        List<Order> orders = orderService.list(
                Wrappers.<Order>lambdaQuery()
                        .eq(Order::getUserId, user.getId())
                        .eq(storeId != null, Order::getStoreId, storeId)
                        .orderByDesc(Order::getCreatedAt));
        return ApiResponse.ok(orders);
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        List<OrderItem> items = orderItemService.list(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, id));
        Map<String, Object> payload = new HashMap<>();
        payload.put("order", order);
        payload.put("items", items);
        return ApiResponse.ok(payload);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Order> cancel(@PathVariable Long id) {
        User user = getCurrentUser();
        Order order = orderService.cancelOrder(user.getId(), id);
        return ApiResponse.ok(order);
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<Order> pay(@PathVariable Long id) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"CREATED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前订单状态不可支付");
        }
        order = orderService.updateStatus(id, "PAID");
        return ApiResponse.ok(order);
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Order> complete(@PathVariable Long id) {
        User user = getCurrentUser();
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"PAID".equals(order.getStatus()) && !"COOKING".equals(order.getStatus()) && !"DELIVERING".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前订单状态不可完成");
        }
        order = orderService.updateStatus(id, "COMPLETED");
        return ApiResponse.ok(order);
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
