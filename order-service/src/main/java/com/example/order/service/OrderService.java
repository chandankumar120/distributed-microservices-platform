package com.example.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.example.order.enums.OrderStatus;
import com.example.order.model.OrderData;
import com.example.order.model.OrderItems;
import com.example.order.model.Orders;
import com.example.order.repository.OrderRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class OrderService {
    private final RestClient cartRestClient;
    private final RestClient productRestClient;
    private final HttpServletRequest request;
    private final OrderRepository orderRepository;
    private final String productServiceUrl;

    public OrderService(HttpServletRequest request, OrderRepository orderRepository,
            @Value("${services.cart.url:http://localhost:8083/api/cart}") String cartServiceUrl,
            @Value("${services.product.url:http://localhost:8081/api/products}") String productServiceUrl) {
        this.orderRepository = orderRepository;
        this.request = request;
        this.productServiceUrl = productServiceUrl;
        this.cartRestClient = RestClient.builder().baseUrl(cartServiceUrl).build();
        this.productRestClient = RestClient.builder().baseUrl(productServiceUrl).build();
    }

    public String getToken() {
        return request.getHeader("Authorization");
    }

    public Map<String, Object> getOrdersHistory(Map<String, Object> params) {

        Map<String, Object> orders = new LinkedHashMap<>();
        return orders;
    }

    public Map<String, Object> getOrderDetails(Long orderId) {

        Orders order = orderRepository.getReferenceById(orderId);

        Map<String, Object> orderDetails = new LinkedHashMap<>();
        orderDetails.put("orderId", orderId);
        orderDetails.put("userId", order.getUserId());
        orderDetails.put("status", order.getStatus());
        orderDetails.put("subTotal", order.getSubTotal());
        orderDetails.put("total", order.getTotal());

        List<Map<String, Object>> orderItems = new ArrayList<>();

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> orderData = objectMapper.readValue(order.getOrderData().getDescription(),
                new TypeReference<Map<String, Object>>() {
                });

        return orderDetails;
    }

    @Transactional
    public Map<String, Object> createOrder(Map<String, Object> cart) {
        Map<String, Object> latestCartData = cartRestClient.get()
                .uri("")
                .header("Authorization", this.getToken())
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });
        cart.putAll(latestCartData);

        boolean isAllowCheckout = Boolean.TRUE.equals(cart.get("isAllowCheckout"));
        String checkoutErrorMessage = String.valueOf(cart.get("errorMessage"));
        if (!isAllowCheckout) {
            throw new ResponseStatusException(
                    HttpStatus.OK,
                    checkoutErrorMessage);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cartItems = cart.get("items") != null
                ? (List<Map<String, Object>>) cart.get("items")
                : Collections.emptyList();

        Orders savedOrder;
        try {
            List<OrderItems> orderItems = new ArrayList<>();

            for (Map<String, Object> item : cartItems) {
                Long productId = ((Number) item.get("productId")).longValue();
                Long quantity = ((Number) item.get("quantity")).longValue();
                BigDecimal price = new BigDecimal(item.get("price").toString());

                boolean isReserved = Boolean.TRUE.equals(productRestClient.get()
                        .uri("/{productId}/reserveQuantity/{amount}", productId, quantity)
                        .header("Authorization", this.getToken())
                        .retrieve().body(Boolean.class));

                if (isReserved) {
                    OrderItems orderItem = new OrderItems();
                    orderItem.setProductId(productId);
                    orderItem.setAmount(quantity);
                    orderItem.setPrice(price);
                    orderItems.add(orderItem);
                } else {
                    for (OrderItems reservedProduct : orderItems) {
                        productRestClient.get()
                                .uri("/{productId}/releaseQuantity/{amount}",
                                        reservedProduct.getProductId(),
                                        reservedProduct.getAmount())
                                .header("Authorization", this.getToken())
                                .retrieve().body(Boolean.class);
                    }
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Some products have insufficient stock.");
                }
            }

            OrderData orderData = new OrderData();
            ObjectMapper objectMapper = new ObjectMapper();
            orderData.setDescription(objectMapper.writeValueAsString(cart));

            Long orderId = ((Number) cart.get("orderId")).longValue();

            Orders order = new Orders();
            if (orderId > 0) {
                order.setOrderId(orderId);
            }
            order.setUserId(((Number) cart.get("userId")).longValue());
            order.setAmount(((Number) cart.get("totalAmount")).longValue());
            order.setTotal(new BigDecimal(cart.get("cartTotal").toString()));
            order.setSubTotal(new BigDecimal(cart.get("cartTotal").toString()));
            order.setStatus(OrderStatus.OPEN);
            order.setOrderItems(orderItems);
            order.setOrderData(orderData);

            savedOrder = orderRepository.save(order);

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Order creation failed: " + e.getMessage());
        }

        Map<String, Object> response = new HashMap<>();
        if (savedOrder != null) {

            cartRestClient.get()
                    .uri("/clear")
                    .header("Authorization", this.getToken())
                    .retrieve()
                    .body(boolean.class);

            response.put("success", true);
            response.put("orderId", savedOrder.getOrderId());
            response.put("message", "Order created successfully");
            return response;
        }
        return response;
    }
}
