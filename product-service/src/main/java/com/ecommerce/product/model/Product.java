package com.ecommerce.product.model;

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
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1, nullable = false)
    private String status = "A";

    @Column(nullable = false)
    private Long quantity = 0L;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false, updatable = false, length = 22)
    private String createdAt;

    @Column(nullable = false, length = 22)
    private String updatedAt;

    @NotEmpty(message = "Categories cannot be blank")
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    List<ProductCategories> productCategories = new ArrayList<ProductCategories>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @MapKey(name = "langCode")
    private Map<String, ProductDescriptions> productDescriptions = new HashMap<String, ProductDescriptions>();

    @PrePersist
    protected void onCreate() {
        long timestamp = Instant.now().getEpochSecond();
        this.createdAt = String.valueOf(timestamp);
        this.updatedAt = String.valueOf(timestamp);
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = String.valueOf(Instant.now().getEpochSecond());
    }

    public Map<String, ProductDescriptions> getProductDescriptions() {
        return this.productDescriptions;
    }

    public void setProductDescriptions(Map<String, ProductDescriptions> productDescriptions) {
        this.productDescriptions.clear();
        if (productDescriptions != null) {
            productDescriptions.forEach((lang, desc) -> {
                desc.setLangCode((String) lang);
                desc.setProduct(this);
                this.productDescriptions.put((String) lang, (ProductDescriptions) desc);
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

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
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
