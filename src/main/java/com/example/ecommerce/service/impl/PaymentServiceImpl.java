package com.example.ecommerce.service.impl;

import com.example.ecommerce.dto.payment.PaymentRequest;
import com.example.ecommerce.dto.payment.PaymentResponse;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.Payment;
import com.example.ecommerce.entity.enums.OrderStatus;
import com.example.ecommerce.entity.enums.PaymentStatus;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.service.PaymentService;
import com.example.ecommerce.util.EntityMapper;
import com.example.ecommerce.util.SecurityUtils;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final EntityMapper entityMapper;
    private final SecurityUtils securityUtils;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository,
                              EntityMapper entityMapper, SecurityUtils securityUtils) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.entityMapper = entityMapper;
        this.securityUtils = securityUtils;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));
        securityUtils.validateAdminOrOwner(order.getUser().getId());
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id: " + order.getId()));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Payment is already completed");
        }

        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionId(request.getTransactionId());
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return entityMapper.toPaymentResponse(paymentRepository.save(payment));
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        securityUtils.validateAdminOrOwner(order.getUser().getId());
        return entityMapper.toPaymentResponse(paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id: " + orderId)));
    }
}
