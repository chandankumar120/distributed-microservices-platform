package com.ecommerce.product.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.utility.ProductSpecification;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> getProducts(Map<String, String> params, Pageable pageable) {
        Specification<Product> spec = ProductSpecification.getProduct(params);

        Page<Product> products = productRepository.findAll(spec, pageable);
        return products;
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

