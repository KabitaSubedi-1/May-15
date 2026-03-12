package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ApiResponse;
import com.example.ecommerce.dto.admin.DashboardResponse;
import com.example.ecommerce.dto.admin.OrdersReportResponse;
import com.example.ecommerce.dto.admin.SalesReportResponse;
import com.example.ecommerce.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard fetched successfully", adminService.getDashboard()));
    }

    @GetMapping("/sales-report")
    public ResponseEntity<ApiResponse<SalesReportResponse>> getSalesReport() {
        return ResponseEntity.ok(ApiResponse.success("Sales report fetched successfully", adminService.getSalesReport()));
    }

    @GetMapping("/orders-report")
    public ResponseEntity<ApiResponse<OrdersReportResponse>> getOrdersReport() {
        return ResponseEntity.ok(ApiResponse.success("Orders report fetched successfully", adminService.getOrdersReport()));
    }
}
