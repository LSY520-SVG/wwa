package com.catering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.catering.dto.CreateOrderRequest;
import com.catering.entity.Order;

public interface OrderService extends IService<Order> {
    Order createOrder(Long userId, CreateOrderRequest request);

    Order cancelOrder(Long userId, Long orderId);

    Order updateStatus(Long orderId, String status);
}
