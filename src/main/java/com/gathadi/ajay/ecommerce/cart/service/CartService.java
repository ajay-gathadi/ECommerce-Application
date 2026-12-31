package com.gathadi.ajay.ecommerce.cart.service;

import com.gathadi.ajay.ecommerce.cart.dataTransferObjects.CartResponse;

public interface CartService {
    CartResponse addProductToCart(Long productId, Integer quantity);
}
