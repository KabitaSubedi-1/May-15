package com.example.ecommerce.service;

import com.example.ecommerce.dto.cart.AddToCartRequest;
import com.example.ecommerce.dto.cart.CartResponse;
import com.example.ecommerce.dto.cart.UpdateCartItemRequest;

public interface CartService {

    CartResponse addToCart(AddToCartRequest request);

    CartResponse getCartByUserId(Long userId);

    CartResponse updateCartItem(Long cartItemId, UpdateCartItemRequest request);

    void removeCartItem(Long cartItemId);
}
