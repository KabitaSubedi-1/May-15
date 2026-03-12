package com.example.ecommerce.service.impl;

import com.example.ecommerce.dto.order.OrderResponse;
import com.example.ecommerce.dto.order.OrderStatusUpdateRequest;
import com.example.ecommerce.dto.order.PlaceOrderRequest;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.CartItem;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Payment;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.entity.enums.OrderStatus;
import com.example.ecommerce.entity.enums.PaymentStatus;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.util.EntityMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartServiceImpl cartService;
    private final EntityMapper entityMapper;

    public OrderServiceImpl(OrderRepository orderRepository, PaymentRepository paymentRepository,
                            ProductRepository productRepository, UserRepository userRepository,
                            CartServiceImpl cartService, EntityMapper entityMapper) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));
        Cart cart = cartService.getCartByUser(request.getUserId());
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(request.getShippingAddress());
        order.setNotes(request.getNotes());
        order.setOrderedAt(LocalDateTime.now());
        order.setTotalAmount(cart.getTotalAmount());

        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> toOrderItem(order, cartItem)).toList();
        order.setItems(orderItems);

        // Reduce stock as part of checkout.
        for (CartItem item : cart.getItems()) {
            int remaining = item.getProduct().getStockQuantity() - item.getQuantity();
            if (remaining < 0) {
                throw new BadRequestException("Insufficient stock for product: " + item.getProduct().getName());
            }
            item.getProduct().setStockQuantity(remaining);
            productRepository.save(item.getProduct());
        }

        Order savedOrder = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(savedOrder.getTotalAmount());
        payment.setPaymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        paymentRepository.save(payment);
        savedOrder.setPayment(payment);

        cartService.clearCart(cart);
        return entityMapper.toOrderResponse(savedOrder);
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderedAtDesc(userId).stream()
                .map(entityMapper::toOrderResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(entityMapper::toOrderResponse).toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(request.getStatus());
        return entityMapper.toOrderResponse(orderRepository.save(order));
    }

    private OrderItem toOrderItem(Order order, CartItem cartItem) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProduct(cartItem.getProduct());
        item.setProductName(cartItem.getProduct().getName());
        item.setUnitPrice(cartItem.getUnitPrice());
        item.setQuantity(cartItem.getQuantity());
        item.setTotalPrice(cartItem.getTotalPrice());
        return item;
    }
}
