package com.catering.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.CreateOrderRequest;
import com.catering.dto.OrderItemRequest;
import com.catering.entity.Combo;
import com.catering.entity.Dish;
import com.catering.entity.Order;
import com.catering.entity.OrderItem;
import com.catering.mapper.ComboMapper;
import com.catering.mapper.DishMapper;
import com.catering.mapper.OrderItemMapper;
import com.catering.mapper.OrderMapper;
import com.catering.service.OrderService;
import com.catering.util.OrderNoUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final ComboMapper comboMapper;

    public OrderServiceImpl(OrderItemMapper orderItemMapper, DishMapper dishMapper, ComboMapper comboMapper) {
        this.orderItemMapper = orderItemMapper;
        this.dishMapper = dishMapper;
        this.comboMapper = comboMapper;
    }

    @Override
    @Transactional
    public Order createOrder(Long userId, CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "订单项不能为空");
        }

        Order order = new Order();
        order.setOrderNo(OrderNoUtil.nextOrderNo());
        order.setUserId(userId);
        order.setStoreId(request.getStoreId());
        order.setStatus("CREATED");
        order.setDiningType(request.getDiningType());
        order.setNote(request.getNote());

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest item : request.getItems()) {
            String itemType = item.getItemType().toUpperCase();
            if ("DISH".equals(itemType)) {
                Dish dish = dishMapper.selectById(item.getItemId());
                if (dish == null || "OFF_SALE".equalsIgnoreCase(dish.getStatus())) {
                    throw new BusinessException(ErrorCode.NOT_FOUND, "菜品不可售");
                }
                if (!request.getStoreId().equals(dish.getStoreId())) {
                    throw new BusinessException(ErrorCode.CONFLICT, "订单中的菜品不属于当前门店");
                }
                int stock = dish.getStock() == null ? 0 : dish.getStock();
                int sold = dish.getSoldCount() == null ? 0 : dish.getSoldCount();
                if (stock < item.getQuantity()) {
                    throw new BusinessException(ErrorCode.CONFLICT, "菜品库存不足");
                }
                BigDecimal discount = dish.getDiscount() == null ? BigDecimal.ONE : dish.getDiscount();
                BigDecimal price = dish.getPrice().multiply(discount).setScale(2, RoundingMode.HALF_UP);
                total = total.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));

                dish.setStock(stock - item.getQuantity());
                dish.setSoldCount(sold + item.getQuantity());
                dishMapper.updateById(dish);

                OrderItem orderItem = new OrderItem();
                orderItem.setItemType("DISH");
                orderItem.setItemId(dish.getId());
                orderItem.setItemName(dish.getName());
                orderItem.setItemPrice(price);
                orderItem.setQuantity(item.getQuantity());
                orderItems.add(orderItem);
            } else if ("COMBO".equals(itemType)) {
                Combo combo = comboMapper.selectById(item.getItemId());
                if (combo == null || "OFF_SALE".equalsIgnoreCase(combo.getStatus())) {
                    throw new BusinessException(ErrorCode.NOT_FOUND, "套餐不可售");
                }
                if (!request.getStoreId().equals(combo.getStoreId())) {
                    throw new BusinessException(ErrorCode.CONFLICT, "订单中的套餐不属于当前门店");
                }
                int comboStock = combo.getStock() == null ? 0 : combo.getStock();
                if (comboStock < item.getQuantity()) {
                    throw new BusinessException(ErrorCode.CONFLICT, "套餐库存不足");
                }
                BigDecimal price = combo.getPrice();
                total = total.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));

                combo.setStock(comboStock - item.getQuantity());
                comboMapper.updateById(combo);

                OrderItem orderItem = new OrderItem();
                orderItem.setItemType("COMBO");
                orderItem.setItemId(combo.getId());
                orderItem.setItemName(combo.getName());
                orderItem.setItemPrice(price);
                orderItem.setQuantity(item.getQuantity());
                orderItems.add(orderItem);
            } else {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "未知商品类型");
            }
        }

        order.setAmount(total.setScale(2, RoundingMode.HALF_UP));
        baseMapper.insert(order);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
            orderItemMapper.insert(orderItem);
        }

        return order;
    }

    @Override
    @Transactional
    public Order cancelOrder(Long userId, Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"CREATED".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前订单状态不可取消");
        }
        order.setStatus("CANCELLED");
        baseMapper.updateById(order);

        List<OrderItem> items = orderItemMapper.selectList(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            if ("DISH".equals(item.getItemType())) {
                Dish dish = dishMapper.selectById(item.getItemId());
                if (dish != null) {
                    int stock = dish.getStock() == null ? 0 : dish.getStock();
                    int sold = dish.getSoldCount() == null ? 0 : dish.getSoldCount();
                    dish.setStock(stock + item.getQuantity());
                    dish.setSoldCount(Math.max(0, sold - item.getQuantity()));
                    dishMapper.updateById(dish);
                }
            } else if ("COMBO".equals(item.getItemType())) {
                Combo combo = comboMapper.selectById(item.getItemId());
                if (combo != null) {
                    int comboStock = combo.getStock() == null ? 0 : combo.getStock();
                    combo.setStock(comboStock + item.getQuantity());
                    comboMapper.updateById(combo);
                }
            }
        }

        return order;
    }

    @Override
    public Order updateStatus(Long orderId, String status) {
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        order.setStatus(status);
        baseMapper.updateById(order);
        return order;
    }
}
