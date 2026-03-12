package com.example.ecommerce.dto.admin;

import java.math.BigDecimal;

public class SalesReportResponse {

    private final long totalOrders;
    private final long paidOrders;
    private final BigDecimal totalRevenue;
    private final BigDecimal averageOrderValue;

    public SalesReportResponse(long totalOrders, long paidOrders, BigDecimal totalRevenue, BigDecimal averageOrderValue) {
        this.totalOrders = totalOrders;
        this.paidOrders = paidOrders;
        this.totalRevenue = totalRevenue;
        this.averageOrderValue = averageOrderValue;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public long getPaidOrders() {
        return paidOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
}
