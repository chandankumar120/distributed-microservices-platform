/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.stereotype.Service
 */
package com.example.product.service;

import com.example.product.model.Categories;
import com.example.product.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Page<Categories> getAllCategories(Pageable pageable) {
        return this.categoryRepository.findAll(pageable);
    }

    public Categories getCategoryById(Long id) {
        return (Categories)this.categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }

    public Categories updateCategoryById(Long id, Categories categoryData) {
        return (Categories)this.categoryRepository.save(categoryData);
    }

    public Categories createCategory(Categories categoryData) {
        return (Categories)this.categoryRepository.save(categoryData);
    }

    public boolean deleteCategory(Long id) {
        if (!this.categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        this.categoryRepository.deleteById(id);
        return true;
    }
}

