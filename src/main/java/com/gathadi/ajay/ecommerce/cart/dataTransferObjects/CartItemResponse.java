package com.gathadi.ajay.ecommerce.cart.dataTransferObjects;

import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
    private Long cartItemId;
    private CartResponse cart;
    private ProductResponse product;
    private Integer quantity;
    private Double discount;
    private Double productPrice;
}
