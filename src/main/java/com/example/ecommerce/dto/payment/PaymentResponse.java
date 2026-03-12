package com.example.ecommerce.dto.payment;

import com.example.ecommerce.entity.enums.PaymentMethod;
import com.example.ecommerce.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private final Long paymentId;
    private final Long orderId;
    private final String paymentReference;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus status;
    private final BigDecimal amount;
    private final String transactionId;
    private final LocalDateTime paidAt;

    public PaymentResponse(Long paymentId, Long orderId, String paymentReference, PaymentMethod paymentMethod,
                           PaymentStatus status, BigDecimal amount, String transactionId, LocalDateTime paidAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentReference = paymentReference;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.amount = amount;
        this.transactionId = transactionId;
        this.paidAt = paidAt;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
