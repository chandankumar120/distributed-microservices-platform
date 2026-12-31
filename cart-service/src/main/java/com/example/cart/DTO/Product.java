/*
 * Decompiled with CFR 0.152.
 */
package com.example.cart.DTO;

import com.example.cart.DTO.Descriptions;
import java.util.List;
import java.util.Map;

public record Product(Long id, double price, Character status, Long quantity, Long orderId, List<Long> productCategories, Map<String, Descriptions> productDescriptions) {
}

