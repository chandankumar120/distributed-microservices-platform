/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.example.product.repository;

import com.example.product.model.Categories;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository
extends JpaRepository<Categories, Long> {
}

