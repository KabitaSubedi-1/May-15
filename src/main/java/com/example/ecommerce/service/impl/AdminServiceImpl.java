package com.example.ecommerce.service.impl;

import com.example.ecommerce.dto.admin.DashboardResponse;
import com.example.ecommerce.dto.admin.OrdersReportResponse;
import com.example.ecommerce.dto.admin.SalesReportResponse;
import com.example.ecommerce.entity.enums.OrderStatus;
import com.example.ecommerce.entity.enums.PaymentStatus;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.AdminService;
import com.example.ecommerce.util.EntityMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final EntityMapper entityMapper;

    public AdminServiceImpl(UserRepository userRepository, ProductRepository productRepository,
                            CategoryRepository categoryRepository, OrderRepository orderRepository,
                            PaymentRepository paymentRepository, EntityMapper entityMapper) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    public DashboardResponse getDashboard() {
        return entityMapper.toDashboardResponse(
                userRepository.count(),
                productRepository.count(),
                categoryRepository.count(),
                orderRepository.count(),
                paymentRepository.sumSuccessfulPayments(),
                productRepository.countByStockQuantityLessThanEqual(5)
        );
    }

    @Override
    public SalesReportResponse getSalesReport() {
        long totalOrders = orderRepository.count();
        long paidOrders = paymentRepository.countByStatus(PaymentStatus.SUCCESS);
        BigDecimal totalRevenue = paymentRepository.sumSuccessfulPayments();
        BigDecimal averageOrderValue = totalOrders == 0
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);
        return entityMapper.toSalesReportResponse(totalOrders, paidOrders, totalRevenue, averageOrderValue);
    }

    @Override
    public OrdersReportResponse getOrdersReport() {
        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            statusBreakdown.put(status.name(), orderRepository.countByStatus(status));
        }
        return entityMapper.toOrdersReportResponse(statusBreakdown);
    }
}
