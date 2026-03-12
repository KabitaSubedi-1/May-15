package com.example.ecommerce.service;

import com.example.ecommerce.dto.admin.DashboardResponse;
import com.example.ecommerce.dto.admin.OrdersReportResponse;
import com.example.ecommerce.dto.admin.SalesReportResponse;

public interface AdminService {

    DashboardResponse getDashboard();

    SalesReportResponse getSalesReport();

    OrdersReportResponse getOrdersReport();
}
