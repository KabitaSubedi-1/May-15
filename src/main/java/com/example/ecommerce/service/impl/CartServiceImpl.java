package com.example.ecommerce.service.impl;

import com.example.ecommerce.dto.cart.AddToCartRequest;
import com.example.ecommerce.dto.cart.CartResponse;
import com.example.ecommerce.dto.cart.UpdateCartItemRequest;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.CartItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.util.EntityMapper;
import com.example.ecommerce.util.SecurityUtils;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final EntityMapper entityMapper;
    private final SecurityUtils securityUtils;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository,
                           ProductRepository productRepository, EntityMapper entityMapper,
                           SecurityUtils securityUtils) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.entityMapper = entityMapper;
        this.securityUtils = securityUtils;
    }

    @Override
    @Transactional
    public CartResponse addToCart(AddToCartRequest request) {
        Cart cart = getCartByUser(request.getUserId());
        Product product = getProduct(request.getProductId());
        validateRequestedQuantity(product, request.getQuantity());

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(CartItem::new);
        boolean isNewItem = item.getId() == null;

        item.setCart(cart);
        item.setProduct(product);
        int newQuantity = item.getId() == null ? request.getQuantity() : item.getQuantity() + request.getQuantity();
        validateRequestedQuantity(product, newQuantity);
        item.setQuantity(newQuantity);
        item.setUnitPrice(product.getPrice());
        item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(newQuantity)));
        cartItemRepository.save(item);
        if (isNewItem) {
            cart.getItems().add(item);
        }

        recalculateCart(cart);
        return entityMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    public CartResponse getCartByUserId(Long userId) {
        return entityMapper.toCartResponse(getCartByUser(userId));
    }

    @Override
    @Transactional
    public CartResponse updateCartItem(Long cartItemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));
        securityUtils.validateAdminOrOwner(item.getCart().getUser().getId());
        validateRequestedQuantity(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(item.getProduct().getPrice());
        item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        cartItemRepository.save(item);
        recalculateCart(item.getCart());
        return entityMapper.toCartResponse(cartRepository.save(item.getCart()));
    }

    @Override
    @Transactional
    public void removeCartItem(Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));
        securityUtils.validateAdminOrOwner(item.getCart().getUser().getId());
        Cart cart = item.getCart();
        cart.getItems().removeIf(existing -> existing.getId().equals(cartItemId));
        cartItemRepository.delete(item);
        recalculateCart(cart);
        cartRepository.save(cart);
    }

    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }

    public Cart getCartByUser(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    private void validateRequestedQuantity(Product product, Integer quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }
        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }
    }

    private void recalculateCart(Cart cart) {
        Cart managedCart = cartRepository.findById(cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found with id: " + cart.getId()));
        BigDecimal total = managedCart.getItems().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        managedCart.setTotalAmount(total);
        cart.setTotalAmount(total);
    }
}
