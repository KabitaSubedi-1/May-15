package com.example.ecommerce.dto.admin;

import java.math.BigDecimal;

public class DashboardResponse {

    private final long totalUsers;
    private final long totalProducts;
    private final long totalCategories;
    private final long totalOrders;
    private final BigDecimal totalRevenue;
    private final long lowStockProducts;

    public DashboardResponse(long totalUsers, long totalProducts, long totalCategories, long totalOrders,
                             BigDecimal totalRevenue, long lowStockProducts) {
        this.totalUsers = totalUsers;
        this.totalProducts = totalProducts;
        this.totalCategories = totalCategories;
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.lowStockProducts = lowStockProducts;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public long getTotalCategories() {
        return totalCategories;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public long getLowStockProducts() {
        return lowStockProducts;
    }
}
