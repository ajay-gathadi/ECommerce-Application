package com.gathadi.ajay.ecommerce.cart.dataTransferObjects;

import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
    private Long cartId;
    private ProductResponse product;
    private Double totalPrice = 0.0;
}
