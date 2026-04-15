package com.catering.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SalesStatsResponse {
    private BigDecimal totalRevenue;
    private long paidOrderCount;
    private BigDecimal averageOrderAmount;
    private List<PieItem> statusDistribution;
    private List<PieItem> diningTypeDistribution;
    private List<AmountItem> categorySales;
    private List<TopItem> itemSalesTop;
    private List<TrendItem> revenueTrend;

    @Data
    @AllArgsConstructor
    public static class PieItem {
        private String name;
        private long value;
    }

    @Data
    @AllArgsConstructor
    public static class AmountItem {
        private String name;
        private BigDecimal amount;
        private long quantity;
    }

    @Data
    @AllArgsConstructor
    public static class TopItem {
        private String name;
        private BigDecimal amount;
        private long quantity;
        private String itemType;
        private String imageUrl;
    }

    @Data
    @AllArgsConstructor
    public static class TrendItem {
        private String date;
        private BigDecimal revenue;
        private long orders;
    }
}
