package com.gathadi.ajay.ecommerce.cart.service;

import com.gathadi.ajay.ecommerce.cart.dataTransferObjects.CartResponse;
import com.gathadi.ajay.ecommerce.cart.model.Cart;
import com.gathadi.ajay.ecommerce.cart.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CartServiceImplementation implements CartService {
    private final CartRepository cartRepository;

    public CartServiceImplementation(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Override
    public CartResponse addProductToCart(Long productId, Integer quantity) {
        Optional<Cart> userCart = cartRepository.findCartByUsername(username);
    }
}
