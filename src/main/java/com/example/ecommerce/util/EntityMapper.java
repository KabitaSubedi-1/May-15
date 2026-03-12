package com.example.ecommerce.util;

import com.example.ecommerce.dto.PagedResponse;
import com.example.ecommerce.dto.admin.DashboardResponse;
import com.example.ecommerce.dto.admin.OrdersReportResponse;
import com.example.ecommerce.dto.admin.SalesReportResponse;
import com.example.ecommerce.dto.cart.CartItemResponse;
import com.example.ecommerce.dto.cart.CartResponse;
import com.example.ecommerce.dto.category.CategoryResponse;
import com.example.ecommerce.dto.order.OrderItemResponse;
import com.example.ecommerce.dto.order.OrderResponse;
import com.example.ecommerce.dto.payment.PaymentResponse;
import com.example.ecommerce.dto.product.ProductResponse;
import com.example.ecommerce.dto.user.UserResponse;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.CartItem;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Payment;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class EntityMapper {

    public UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getPhone(), user.getAddress(), user.getRole(), user.isEnabled(), user.getCreatedAt());
    }

    public CategoryResponse toCategoryResponse(Category category) {
        long productCount = category.getProducts() == null ? 0 : category.getProducts().size();
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), productCount);
    }

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(product.getId(), product.getSku(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStockQuantity(), product.getImageUrl(), product.isActive(),
                product.getCategory().getId(), product.getCategory().getName());
    }

    public PagedResponse<ProductResponse> toPagedProductResponse(Page<Product> page) {
        return new PagedResponse<>(page.getContent().stream().map(this::toProductResponse).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

    public CartItemResponse toCartItemResponse(CartItem cartItem) {
        return new CartItemResponse(cartItem.getId(), cartItem.getProduct().getId(),
                cartItem.getProduct().getName(), cartItem.getQuantity(), cartItem.getUnitPrice(),
                cartItem.getTotalPrice());
    }

    public CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(this::toCartItemResponse).toList();
        return new CartResponse(cart.getId(), cart.getUser().getId(), items, cart.getTotalAmount());
    }

    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getProduct().getId(), item.getProductName(), item.getQuantity(),
                item.getUnitPrice(), item.getTotalPrice());
    }

    public OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getUser().getId(), order.getStatus(),
                order.getTotalAmount(), order.getShippingAddress(), order.getNotes(), order.getOrderedAt(),
                order.getPayment() == null ? null : order.getPayment().getStatus(),
                order.getItems().stream().map(this::toOrderItemResponse).toList());
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getOrder().getId(), payment.getPaymentReference(),
                payment.getPaymentMethod(), payment.getStatus(), payment.getAmount(), payment.getTransactionId(),
                payment.getPaidAt());
    }

    public DashboardResponse toDashboardResponse(long totalUsers, long totalProducts, long totalCategories,
                                                 long totalOrders, BigDecimal totalRevenue, long lowStockProducts) {
        return new DashboardResponse(totalUsers, totalProducts, totalCategories, totalOrders, totalRevenue,
                lowStockProducts);
    }

    public SalesReportResponse toSalesReportResponse(long totalOrders, long paidOrders, BigDecimal totalRevenue,
                                                     BigDecimal averageOrderValue) {
        return new SalesReportResponse(totalOrders, paidOrders, totalRevenue, averageOrderValue);
    }

    public OrdersReportResponse toOrdersReportResponse(Map<String, Long> statusBreakdown) {
        return new OrdersReportResponse(statusBreakdown);
    }
}
