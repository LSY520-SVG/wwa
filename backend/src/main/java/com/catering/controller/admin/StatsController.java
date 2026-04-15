package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.dto.SalesStatsResponse;
import com.catering.dto.StatsResponse;
import com.catering.entity.Category;
import com.catering.entity.Combo;
import com.catering.entity.Dish;
import com.catering.entity.Order;
import com.catering.entity.OrderItem;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.CategoryService;
import com.catering.service.ComboService;
import com.catering.service.DishService;
import com.catering.service.OrderItemService;
import com.catering.service.OrderService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stats")
public class StatsController {
    private static final Set<String> SALES_STATUSES =
            Set.of("PAID", "COOKING", "DELIVERING", "READY", "COMPLETED");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final UserService userService;
    private final DishService dishService;
    private final ComboService comboService;
    private final CategoryService categoryService;

    public StatsController(
            OrderService orderService,
            OrderItemService orderItemService,
            UserService userService,
            DishService dishService,
            ComboService comboService,
            CategoryService categoryService) {
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.userService = userService;
        this.dishService = dishService;
        this.comboService = comboService;
        this.categoryService = categoryService;
    }

    @GetMapping("/summary")
    public ApiResponse<StatsResponse> summary() {
        User currentUser = getCurrentUser();
        Long storeId = resolveStoreId(null, currentUser);

        long totalOrders = orderService.count(
                Wrappers.<Order>lambdaQuery().eq(storeId != null, Order::getStoreId, storeId));
        List<Order> revenueOrders = orderService.list(
                Wrappers.<Order>lambdaQuery()
                        .in(Order::getStatus, SALES_STATUSES)
                        .eq(storeId != null, Order::getStoreId, storeId));
        BigDecimal totalRevenue = revenueOrders.stream()
                .map(order -> valueOrZero(order.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long userCount = userService.count();
        List<Dish> hotDishes = dishService.list(
                Wrappers.<Dish>lambdaQuery()
                        .eq(storeId != null, Dish::getStoreId, storeId)
                        .orderByDesc(Dish::getSoldCount)
                        .last("limit 5"));
        return ApiResponse.ok(new StatsResponse(totalOrders, totalRevenue, userCount, hotDishes));
    }

    @GetMapping("/sales")
    public ApiResponse<SalesStatsResponse> sales(
            @RequestParam(value = "storeId", required = false) Long storeId,
            @RequestParam(value = "days", required = false, defaultValue = "30") Integer days) {
        User currentUser = getCurrentUser();
        Long resolvedStoreId = resolveStoreId(storeId, currentUser);
        storeId = resolvedStoreId;

        int safeDays = Math.max(7, Math.min(days == null ? 30 : days, 180));
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(safeDays - 1L);
        LocalDateTime startTime = startDate.atStartOfDay();

        List<Order> periodOrders = orderService.list(
                Wrappers.<Order>lambdaQuery()
                        .ge(Order::getCreatedAt, startTime)
                        .eq(storeId != null, Order::getStoreId, storeId));

        List<Order> salesOrders = periodOrders.stream()
                .filter(order -> SALES_STATUSES.contains(order.getStatus()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = salesOrders.stream()
                .map(order -> valueOrZero(order.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        long paidOrderCount = salesOrders.size();
        BigDecimal averageOrderAmount = paidOrderCount == 0
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(paidOrderCount), 2, RoundingMode.HALF_UP);

        List<SalesStatsResponse.PieItem> statusDistribution = buildStatusDistribution(periodOrders);
        List<SalesStatsResponse.PieItem> diningTypeDistribution = buildDiningDistribution(salesOrders);

        List<OrderItem> salesItems = loadOrderItems(
                salesOrders.stream().map(Order::getId).collect(Collectors.toList()));
        Map<Long, Dish> dishMap = loadDishMap(salesItems);
        Map<Long, Combo> comboMap = loadComboMap(salesItems);
        Map<Long, String> categoryMap = loadCategoryMap(dishMap.values());

        List<SalesStatsResponse.AmountItem> categorySales =
                buildCategorySales(salesItems, dishMap, categoryMap);
        List<SalesStatsResponse.TopItem> itemSalesTop =
                buildItemSalesTop(salesItems, dishMap, comboMap);
        List<SalesStatsResponse.TrendItem> revenueTrend =
                buildRevenueTrend(startDate, today, salesOrders);

        return ApiResponse.ok(new SalesStatsResponse(
                totalRevenue,
                paidOrderCount,
                averageOrderAmount,
                statusDistribution,
                diningTypeDistribution,
                categorySales,
                itemSalesTop,
                revenueTrend));
    }

    private List<SalesStatsResponse.PieItem> buildStatusDistribution(List<Order> orders) {
        Map<String, Long> counter = new LinkedHashMap<>();
        counter.put("待支付", 0L);
        counter.put("已支付", 0L);
        counter.put("制作中", 0L);
        counter.put("配送中", 0L);
        counter.put("已完成", 0L);
        counter.put("已取消", 0L);
        counter.put("其他", 0L);

        for (Order order : orders) {
            String label;
            String status = order.getStatus();
            if ("CREATED".equals(status)) {
                label = "待支付";
            } else if ("PAID".equals(status)) {
                label = "已支付";
            } else if ("COOKING".equals(status)) {
                label = "制作中";
            } else if ("DELIVERING".equals(status) || "READY".equals(status)) {
                label = "配送中";
            } else if ("COMPLETED".equals(status)) {
                label = "已完成";
            } else if ("CANCELLED".equals(status)) {
                label = "已取消";
            } else {
                label = "其他";
            }
            counter.put(label, counter.getOrDefault(label, 0L) + 1L);
        }

        return counter.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(entry -> new SalesStatsResponse.PieItem(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private List<SalesStatsResponse.PieItem> buildDiningDistribution(List<Order> orders) {
        Map<String, Long> counter = new LinkedHashMap<>();
        counter.put("堂食", 0L);
        counter.put("外带", 0L);
        counter.put("外卖", 0L);
        counter.put("其他", 0L);

        for (Order order : orders) {
            String label;
            String diningType = order.getDiningType();
            if ("DINE_IN".equals(diningType)) {
                label = "堂食";
            } else if ("TAKE_OUT".equals(diningType)) {
                label = "外带";
            } else if ("DELIVERY".equals(diningType)) {
                label = "外卖";
            } else {
                label = "其他";
            }
            counter.put(label, counter.getOrDefault(label, 0L) + 1L);
        }

        return counter.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(entry -> new SalesStatsResponse.PieItem(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private List<OrderItem> loadOrderItems(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return List.of();
        }
        List<OrderItem> items = new ArrayList<>();
        int batchSize = 500;
        for (int i = 0; i < orderIds.size(); i += batchSize) {
            List<Long> batch = orderIds.subList(i, Math.min(i + batchSize, orderIds.size()));
            items.addAll(orderItemService.list(
                    Wrappers.<OrderItem>lambdaQuery().in(OrderItem::getOrderId, batch)));
        }
        return items;
    }

    private Map<Long, Dish> loadDishMap(List<OrderItem> items) {
        Set<Long> dishIds = items.stream()
                .filter(item -> "DISH".equals(item.getItemType()) && item.getItemId() != null)
                .map(OrderItem::getItemId)
                .collect(Collectors.toSet());
        if (dishIds.isEmpty()) {
            return Map.of();
        }
        return dishService.list(Wrappers.<Dish>lambdaQuery().in(Dish::getId, dishIds))
                .stream()
                .collect(Collectors.toMap(Dish::getId, dish -> dish, (a, b) -> a));
    }

    private Map<Long, Combo> loadComboMap(List<OrderItem> items) {
        Set<Long> comboIds = items.stream()
                .filter(item -> "COMBO".equals(item.getItemType()) && item.getItemId() != null)
                .map(OrderItem::getItemId)
                .collect(Collectors.toSet());
        if (comboIds.isEmpty()) {
            return Map.of();
        }
        return comboService.list(Wrappers.<Combo>lambdaQuery().in(Combo::getId, comboIds))
                .stream()
                .collect(Collectors.toMap(Combo::getId, combo -> combo, (a, b) -> a));
    }

    private Map<Long, String> loadCategoryMap(Iterable<Dish> dishes) {
        Set<Long> categoryIds = new java.util.HashSet<>();
        for (Dish dish : dishes) {
            if (dish != null && dish.getCategoryId() != null) {
                categoryIds.add(dish.getCategoryId());
            }
        }
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return categoryService.list(
                        Wrappers.<Category>lambdaQuery().in(Category::getId, categoryIds))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
    }

    private List<SalesStatsResponse.AmountItem> buildCategorySales(
            List<OrderItem> items,
            Map<Long, Dish> dishMap,
            Map<Long, String> categoryMap) {
        Map<String, AmountAggregate> aggregateMap = new HashMap<>();
        for (OrderItem item : items) {
            if (!"DISH".equals(item.getItemType())) {
                continue;
            }
            Dish dish = dishMap.get(item.getItemId());
            String categoryName = "未分类";
            if (dish != null && dish.getCategoryId() != null) {
                categoryName = categoryMap.getOrDefault(dish.getCategoryId(), "未分类");
            }

            BigDecimal amount = valueOrZero(item.getItemPrice())
                    .multiply(BigDecimal.valueOf(valueOrZero(item.getQuantity())));
            AmountAggregate aggregate = aggregateMap.computeIfAbsent(categoryName, k -> new AmountAggregate());
            aggregate.amount = aggregate.amount.add(amount);
            aggregate.quantity += valueOrZero(item.getQuantity());
        }

        return aggregateMap.entrySet().stream()
                .map(entry -> new SalesStatsResponse.AmountItem(
                        entry.getKey(),
                        entry.getValue().amount.setScale(2, RoundingMode.HALF_UP),
                        entry.getValue().quantity))
                .sorted(Comparator.comparing(SalesStatsResponse.AmountItem::getAmount).reversed())
                .limit(8)
                .collect(Collectors.toList());
    }

    private List<SalesStatsResponse.TopItem> buildItemSalesTop(
            List<OrderItem> items,
            Map<Long, Dish> dishMap,
            Map<Long, Combo> comboMap) {
        Map<String, TopAggregate> aggregateMap = new HashMap<>();
        for (OrderItem item : items) {
            boolean isCombo = "COMBO".equals(item.getItemType());
            String itemTypeLabel = isCombo ? "套餐" : "菜品";
            String name = itemTypeLabel + "#" + item.getItemId();
            String imageUrl = "";

            if (isCombo) {
                Combo combo = comboMap.get(item.getItemId());
                if (combo != null) {
                    name = combo.getName() + "（套餐）";
                    imageUrl = combo.getImageUrl();
                } else if (item.getItemName() != null && !item.getItemName().isBlank()) {
                    name = item.getItemName() + "（套餐）";
                }
            } else {
                Dish dish = dishMap.get(item.getItemId());
                if (dish != null) {
                    name = dish.getName();
                    imageUrl = dish.getImageUrl();
                } else if (item.getItemName() != null && !item.getItemName().isBlank()) {
                    name = item.getItemName();
                }
            }

            String key = item.getItemType() + "-" + item.getItemId();
            TopAggregate aggregate = aggregateMap.computeIfAbsent(key, k -> new TopAggregate());
            aggregate.name = name;
            aggregate.itemType = itemTypeLabel;
            if (imageUrl != null && !imageUrl.isBlank()) {
                aggregate.imageUrl = imageUrl;
            }
            BigDecimal amount = valueOrZero(item.getItemPrice())
                    .multiply(BigDecimal.valueOf(valueOrZero(item.getQuantity())));
            aggregate.amount = aggregate.amount.add(amount);
            aggregate.quantity += valueOrZero(item.getQuantity());
        }

        return aggregateMap.values().stream()
                .map(aggregate -> new SalesStatsResponse.TopItem(
                        aggregate.name,
                        aggregate.amount.setScale(2, RoundingMode.HALF_UP),
                        aggregate.quantity,
                        aggregate.itemType,
                        aggregate.imageUrl))
                .sorted(Comparator.comparing(SalesStatsResponse.TopItem::getAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<SalesStatsResponse.TrendItem> buildRevenueTrend(
            LocalDate startDate,
            LocalDate endDate,
            List<Order> salesOrders) {
        Map<LocalDate, BigDecimal> dayRevenue = new HashMap<>();
        Map<LocalDate, Long> dayOrders = new HashMap<>();
        for (Order order : salesOrders) {
            if (order.getCreatedAt() == null) {
                continue;
            }
            LocalDate date = order.getCreatedAt().toLocalDate();
            if (date.isBefore(startDate) || date.isAfter(endDate)) {
                continue;
            }
            dayRevenue.put(
                    date,
                    dayRevenue.getOrDefault(date, BigDecimal.ZERO).add(valueOrZero(order.getAmount())));
            dayOrders.put(date, dayOrders.getOrDefault(date, 0L) + 1L);
        }

        List<SalesStatsResponse.TrendItem> trend = new ArrayList<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            trend.add(new SalesStatsResponse.TrendItem(
                    cursor.format(DATE_FORMATTER),
                    dayRevenue.getOrDefault(cursor, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP),
                    dayOrders.getOrDefault(cursor, 0L)));
            cursor = cursor.plusDays(1);
        }
        return trend;
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static class AmountAggregate {
        private BigDecimal amount = BigDecimal.ZERO;
        private long quantity = 0L;
    }

    private static class TopAggregate {
        private String name = "";
        private BigDecimal amount = BigDecimal.ZERO;
        private long quantity = 0L;
        private String itemType = "";
        private String imageUrl = "";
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

    private User getCurrentUser() {
        UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
        if (principal == null) {
            throw new com.catering.common.BusinessException(
                    com.catering.common.ErrorCode.UNAUTHORIZED,
                    "未登录或登录已失效");
        }
        User user = userService.getById(principal.getUserId());
        if (user == null) {
            throw new com.catering.common.BusinessException(
                    com.catering.common.ErrorCode.UNAUTHORIZED,
                    "用户不存在");
        }
        return user;
    }

}