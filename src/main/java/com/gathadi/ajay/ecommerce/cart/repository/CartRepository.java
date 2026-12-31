package com.gathadi.ajay.ecommerce.cart.repository;

import com.gathadi.ajay.ecommerce.cart.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @Query("SELECT c from Cart c WHERE c.user.username = :username")
    Optional<Cart> findCartByUsername(String username);
}
