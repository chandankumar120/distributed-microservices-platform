/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.order.repository;

import com.example.order.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository
extends JpaRepository<Orders, Long> {
}

