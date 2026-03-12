package com.example.ecommerce.dto.admin;

import java.util.Map;

public class OrdersReportResponse {

    private final Map<String, Long> statusBreakdown;

    public OrdersReportResponse(Map<String, Long> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }

    public Map<String, Long> getStatusBreakdown() {
        return statusBreakdown;
    }
}
