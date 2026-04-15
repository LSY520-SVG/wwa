package com.catering.dto;

import com.catering.entity.Dish;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatsResponse {
    private long totalOrders;
    private BigDecimal totalRevenue;
    private long userCount;
    private List<Dish> hotDishes;
}
