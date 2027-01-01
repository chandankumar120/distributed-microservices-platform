package com.ecommerce.product.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="product_categories")
public class ProductCategories {
    @Id
    @Column(nullable=false)
    private Long categoryId;

    @Id
    @ManyToOne
    @JoinColumn(name="product_id")
    @JsonIgnore
    private Product product;

    @JsonCreator(mode=JsonCreator.Mode.DELEGATING)
    public ProductCategories(Long categoryId) {
        this.categoryId = categoryId;
    }

    @JsonValue
    public Long getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}

