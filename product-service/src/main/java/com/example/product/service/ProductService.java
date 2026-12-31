/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.criteria.Expression
 *  org.springframework.beans.BeanUtils
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.domain.Specification
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.example.product.service;

import com.example.product.model.Product;
import com.example.product.repository.ProductRepository;
import jakarta.persistence.criteria.Expression;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> getProducts(@RequestParam Map<String, String> params, Pageable pageable) {
        Specification spec = Specification.unrestricted();
        if (params.get("minPrice") != null) {
            spec = spec.and((Specification & Serializable)(root, query, cb) -> cb.greaterThanOrEqualTo((Expression)root.get("price"), (Comparable)((Object)((String)params.get("minPrice")))));
        }
        if (params.get("maxPrice") != null) {
            spec = spec.and((Specification & Serializable)(root, query, cb) -> cb.lessThanOrEqualTo((Expression)root.get("price"), (Comparable)((Object)((String)params.get("maxPrice")))));
        }
        if (params.get("status") != null) {
            spec = spec.and((Specification & Serializable)(root, query, cb) -> cb.equal((Expression)root.get("status"), params.get("status")));
        }
        if (params.get("categories") != null) {
            List<Long> categories = Arrays.stream(params.get("categories").toString().split(",")).map(Long::valueOf).toList();
            spec = spec.and((Specification & Serializable)(root, query, cb) -> {
                query.distinct(true);
                return root.join("productCategories").get("categoryId").in((Collection)categories);
            });
        }
        return this.productRepository.findAll(spec, pageable);
    }

    public Product getProductById(Long id) {
        return (Product)this.productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public Product saveProduct(Product product) {
        return (Product)this.productRepository.save(product);
    }

    public Product updateProduct(Long id, Product incomingData) {
        Product existingProduct = this.getProductById(id);
        BeanUtils.copyProperties((Object)incomingData, (Object)existingProduct, (String[])new String[]{"id", "createdAt", "updatedAt"});
        return (Product)this.productRepository.save(existingProduct);
    }

    @Transactional
    public Long updateProductAmount(Long productId, Product product) {
        Long amount = product.getQuantity();
        this.productRepository.updateProductAmount(productId, amount);
        return amount;
    }

    @Transactional
    public boolean reserveQuantity(Long productId, Long amount) {
        int updatedRow = this.productRepository.reserveQuantity(productId, amount);
        return updatedRow > 0;
    }

    @Transactional
    public boolean releaseQuantity(Long productId, Long amount) {
        int updatedRow = this.productRepository.releaseQuantity(productId, amount);
        return updatedRow > 0;
    }

    public Page<Product> searchProducts(Character status, BigDecimal maxPrice, Pageable pageable) {
        return this.productRepository.findByStatusAndPriceLessThanEqual(status, maxPrice, pageable);
    }
}

