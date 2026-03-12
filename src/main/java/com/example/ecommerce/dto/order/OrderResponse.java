package com.example.ecommerce.dto.order;

import com.example.ecommerce.entity.enums.OrderStatus;
import com.example.ecommerce.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private final Long orderId;
    private final String orderNumber;
    private final Long userId;
    private final OrderStatus status;
    private final BigDecimal totalAmount;
    private final String shippingAddress;
    private final String notes;
    private final LocalDateTime orderedAt;
    private final PaymentStatus paymentStatus;
    private final List<OrderItemResponse> items;

    public OrderResponse(Long orderId, String orderNumber, Long userId, OrderStatus status, BigDecimal totalAmount,
                         String shippingAddress, String notes, LocalDateTime orderedAt, PaymentStatus paymentStatus,
                         List<OrderItemResponse> items) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.notes = notes;
        this.orderedAt = orderedAt;
        this.paymentStatus = paymentStatus;
        this.items = items;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getOrderedAt() {
        return orderedAt;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
