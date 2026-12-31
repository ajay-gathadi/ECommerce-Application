package com.gathadi.ajay.ecommerce.cart.controller;

import com.gathadi.ajay.ecommerce.cart.dataTransferObjects.CartResponse;
import com.gathadi.ajay.ecommerce.cart.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/api")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/cart/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartResponse> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity) {
        CartResponse cartResponse = cartService.addProductToCart(productId, quantity);
//        return ResponseEntity.created(cartResponse);
        return new ResponseEntity<>(cartResponse, HttpStatus.CREATED);
    }
}
