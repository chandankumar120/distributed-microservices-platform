/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.CascadeType
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.MapKey
 *  jakarta.persistence.OneToMany
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 *  jakarta.validation.constraints.NotEmpty
 */
package com.example.product.model;

import com.example.product.model.ProductCategories;
import com.example.product.model.ProductDescriptions;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name="products")
public class Product {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private Long quantity = 0L;
    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal price = BigDecimal.ZERO;
    @Column(length=1, nullable=false)
    private Character status = Character.valueOf('A');
    @Column(nullable=false, updatable=false)
    private Long createdAt;
    @Column(nullable=false)
    private Long updatedAt;
    @NotEmpty(message="Categories cannot be blank")
    @OneToMany(mappedBy="product", cascade={CascadeType.ALL}, orphanRemoval=true)
    private @NotEmpty(message="Categories cannot be blank") List<ProductCategories> productCategories = new ArrayList<ProductCategories>();
    @OneToMany(mappedBy="product", cascade={CascadeType.ALL}, orphanRemoval=true)
    @MapKey(name="langCode")
    private Map<String, ProductDescriptions> productDescriptions = new HashMap<String, ProductDescriptions>();

    @PrePersist
    protected void onCreate() {
        long timestamp = Instant.now().getEpochSecond();
        this.createdAt = timestamp;
        this.updatedAt = timestamp;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now().getEpochSecond();
    }

    public Map<String, ProductDescriptions> getProductDescriptions() {
        return this.productDescriptions;
    }

    public void setProductDescriptions(Map<String, ProductDescriptions> productDescriptions) {
        this.productDescriptions.clear();
        if (productDescriptions != null) {
            productDescriptions.forEach((lang, desc) -> {
                desc.setLangCode((String)lang);
                desc.setProduct(this);
                this.productDescriptions.put((String)lang, (ProductDescriptions)desc);
            });
        }
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public long getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public Character getStatus() {
        return this.status;
    }

    public void setStatus(Character status) {
        this.status = status;
    }

    public Long getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ProductCategories> getProductCategories() {
        return this.productCategories;
    }

    public void setProductCategories(List<ProductCategories> productCategories) {
        this.productCategories.clear();
        if (productCategories != null) {
            for (ProductCategories prodCat : productCategories) {
                prodCat.setProduct(this);
                this.productCategories.add(prodCat);
            }
        }
    }
}

