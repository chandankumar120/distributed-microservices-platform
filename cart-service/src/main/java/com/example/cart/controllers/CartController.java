/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.example.cart.controllers;

import com.example.cart.model.CartSessionStorage;
import com.example.cart.service.CartService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/cart"})
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping(value={"/clear"})
    public boolean clearCart() {
        boolean cartCleared = this.cartService.clearCart();
        return cartCleared;
    }

    @PostMapping(value={"/add"})
    public ResponseEntity<Map<String, Object>> addToCart(@RequestBody CartSessionStorage request) {
        Map<String, Object> response = this.cartService.addToCart(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(@RequestParam Map<String, Object> params) {
        Map<String, Object> response = this.cartService.getCart(params);
        return ResponseEntity.ok(response);
    }

    @PutMapping(value={"/update/quantity/{productId}"})
    public ResponseEntity<Map<String, Object>> updateCartProductQuantity(@PathVariable Long productId, @RequestBody CartSessionStorage request) {
        Map<String, Object> response = this.cartService.updateCartProductQuantity(productId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping(value={"/product/{productId}"})
    public ResponseEntity<Map<String, Object>> removeCartProduct(@PathVariable Long productId) {
        Map<String, Object> response = this.cartService.removeCartProduct(productId);
        return ResponseEntity.ok(response);
    }
}

