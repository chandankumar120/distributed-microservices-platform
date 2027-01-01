package com.ecommerce.product.service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.ecommerce.product.model.Category;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.utility.CategorySpecification;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Page<Category> getAllCategories(Map<String, String> params, Pageable pageable) {
        Specification<Category> spec = CategorySpecification.getCategories(params);
        return categoryRepository.findAll(spec, pageable);
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }

    public Category updateCategoryById(Long id, Category categoryData) {
        categoryData.setId(id);
        return categoryRepository.save(categoryData);
    }

    public Category createCategory(Category categoryData) {
        return categoryRepository.save(categoryData);
    }

    public boolean deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryRepository.deleteById(id);
        return true;
    }
}

