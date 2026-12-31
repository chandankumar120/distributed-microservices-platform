/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.transaction.Transactional
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.cart.repository;

import com.example.cart.model.CartSessionStorage;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository
extends JpaRepository<CartSessionStorage, Long> {
    public Optional<CartSessionStorage> findByUserIdAndProductId(long var1, long var3);

    public List<CartSessionStorage> findByUserId(long var1);

    public void deleteByUserIdAndProductId(long var1, long var3);

    @Transactional
    public void deleteByUserId(long var1);
}

