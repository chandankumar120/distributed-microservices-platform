/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpServletRequest
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.core.ParameterizedTypeReference
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.client.RestClient
 *  org.springframework.web.server.ResponseStatusException
 */
package com.example.cart.service;

import com.example.cart.DTO.Product;
import com.example.cart.model.CartSessionStorage;
import com.example.cart.repository.CartRepository;
import com.example.cart.utility.UserUtility;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final RestClient productRestClient;
    private final RestClient userRestClient;
    private final HttpServletRequest request;
    private Long userId;

    public CartService(CartRepository cartRepository, HttpServletRequest request, @Value(value="${services.product.url:http://localhost:8081/api/products}") String productServiceUrl, @Value(value="${services.user.url:http://localhost:8081/api/user}") String userServiceUrl) {
        this.request = request;
        this.cartRepository = cartRepository;
        this.productRestClient = RestClient.builder().baseUrl(productServiceUrl).build();
        this.userRestClient = RestClient.builder().baseUrl(userServiceUrl).build();
    }

    public String getToken() {
        return this.request.getHeader("Authorization");
    }

    public Map<String, Object> addToCart(CartSessionStorage items) {
        CartSessionStorage savedItem;
        Product product;
        this.userId = UserUtility.getUserId();
        if (items.getProductId() <= 0L || items.getAmount() <= 0) {
            throw new IllegalArgumentException("Product ID and amount must be greater than zero");
        }
        try {
            product = (Product)this.productRestClient.get().uri("/{id}", new Object[]{items.getProductId()}).header("Authorization", new String[]{this.getToken()}).retrieve().body(Product.class);
        }
        catch (Exception e) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.SERVICE_UNAVAILABLE, "Something went wrong with" + e.getMessage());
        }
        if (product.quantity() < (long)items.getAmount()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.OK, "Product is out of stock");
        }
        Optional<CartSessionStorage> existingItemOpt = this.cartRepository.findByUserIdAndProductId(this.userId, items.getProductId());
        if (existingItemOpt.isPresent()) {
            CartSessionStorage existingItem = existingItemOpt.get();
            existingItem.setAmount(existingItem.getAmount() + items.getAmount());
            savedItem = (CartSessionStorage)this.cartRepository.save(existingItem);
        } else {
            items.setUserId(this.userId);
            savedItem = (CartSessionStorage)this.cartRepository.save(items);
        }
        LinkedHashMap<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("message", "Product added to cart successfully");
        response.put("amount", savedItem.getAmount());
        return response;
    }

    public Map<String, Object> getCart(Map<String, Object> params) {
        this.userId = UserUtility.getUserId();
        List<CartSessionStorage> cartProducts = this.cartRepository.findByUserId(this.userId);
        ArrayList enrichedItems = new ArrayList();
        LinkedHashMap<String, Object> response = new LinkedHashMap<String, Object>();
        int totalAmount = 0;
        double cartTotal = 0.0;
        boolean isAllowCheckout = true;
        Long orderId = 0L;
        for (CartSessionStorage cartItem : cartProducts) {
            LinkedHashMap<String, Object> itemMap = new LinkedHashMap<String, Object>();
            itemMap.put("id", cartItem.getId());
            itemMap.put("productId", cartItem.getProductId());
            itemMap.put("quantity", cartItem.getAmount());
            try {
                Product product = (Product)this.productRestClient.get().uri("/{id}", new Object[]{cartItem.getProductId()}).header("Authorization", new String[]{this.getToken()}).retrieve().body(Product.class);
                boolean inStock = product.quantity() >= (long)cartItem.getAmount();
                itemMap.put("isAvailable", inStock);
                itemMap.put("availableStock", product.quantity());
                if (!inStock) {
                    itemMap.put("statusMessage", "Only " + product.quantity() + " left in stock");
                    isAllowCheckout = false;
                }
                double productTotal = (double)cartItem.getAmount() * Double.valueOf(product.price());
                totalAmount += cartItem.getAmount();
                cartTotal += productTotal;
                itemMap.put("product_total", productTotal);
                itemMap.put("price", product.price());
                orderId = Optional.ofNullable(product.orderId()).orElse(0L);
                String name = product.productDescriptions().get("en").name();
                String description = product.productDescriptions().get("en").description();
                itemMap.put("name", name);
                itemMap.put("description", description);
                if (inStock) {
                    totalAmount += cartItem.getAmount();
                    cartTotal += productTotal;
                }
                enrichedItems.add(itemMap);
            }
            catch (Exception exception) {}
        }
        Map userData = (Map)((List)this.userRestClient.get().uri(uriBuilder -> uriBuilder.path("/profiles").queryParam("isSelected", new Object[]{true}).build(new Object[0])).attribute("isSelected", (Object)true).header("Authorization", new String[]{this.getToken()}).retrieve().body((ParameterizedTypeReference)new ParameterizedTypeReference<List<Map<String, Object>>>(this){})).getFirst();
        userData.put("userId", this.userId);
        userData.put("profileId", userData.get("id"));
        response.put("userId", this.userId);
        response.put("orderId", orderId);
        response.put("userData", userData);
        response.put("totalItems", enrichedItems.size());
        response.put("items", enrichedItems);
        response.put("totalAmount", totalAmount);
        response.put("cartTotal", cartTotal);
        response.put("isAllowCheckout", enrichedItems.size() > 0 ? isAllowCheckout : false);
        if (!isAllowCheckout) {
            response.put("errorMessage", "Some products have insufficient stock.");
        }
        if (enrichedItems.size() == 0) {
            response.put("errorMessage", "Cart doesn't have any items.");
        }
        return response;
    }

    public Map<String, Object> updateCartProductQuantity(Long productId, CartSessionStorage items) {
        this.userId = UserUtility.getUserId();
        Optional<CartSessionStorage> existingItemOpt = this.cartRepository.findByUserIdAndProductId(this.userId, productId);
        HashMap<String, Object> savedResponse = new HashMap<String, Object>();
        savedResponse.put("message", "Product quantity not successfully updated");
        savedResponse.put("product_id", productId);
        if (existingItemOpt.isPresent() && items.getAmount() != 0) {
            CartSessionStorage existingItem = existingItemOpt.get();
            existingItem.setAmount(items.getAmount());
            this.cartRepository.save(existingItem);
            savedResponse.put("message", "Product quantity successfully updated");
            savedResponse.put("product_id", productId);
            savedResponse.put("amount", items.getAmount());
            return savedResponse;
        }
        return savedResponse;
    }

    public boolean clearCart() {
        this.userId = UserUtility.getUserId();
        this.cartRepository.deleteByUserId(this.userId);
        return true;
    }

    @Transactional
    public Map<String, Object> removeCartProduct(Long productId) {
        this.userId = UserUtility.getUserId();
        this.cartRepository.deleteByUserIdAndProductId(this.userId, productId);
        HashMap<String, Object> successResponse = new HashMap<String, Object>();
        successResponse.put("message", "Product removed successfully from the cart");
        successResponse.put("productId", productId);
        return successResponse;
    }
}

