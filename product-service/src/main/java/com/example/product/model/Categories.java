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
 */
package com.example.product.model;

import com.example.product.model.CategoryDescription;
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
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name="categories")
public class Categories {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private Long parentId = 0L;
    @Column(nullable=false)
    private Character status = Character.valueOf('A');
    @Column(nullable=false, updatable=false)
    private Long createdAt;
    @Column(nullable=false)
    private Long updatedAt;
    @OneToMany(mappedBy="category", cascade={CascadeType.ALL}, orphanRemoval=true)
    @MapKey(name="langCode")
    private Map<String, CategoryDescription> categoryDescription = new HashMap<String, CategoryDescription>();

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

    public Map<String, CategoryDescription> getCategoryDescription() {
        return this.categoryDescription;
    }

    public void setCategoryDescription(Map<String, CategoryDescription> categoryDescription) {
        this.categoryDescription.clear();
        if (categoryDescription != null) {
            categoryDescription.forEach((lang, desc) -> {
                desc.setLangCode((String)lang);
                desc.setCategory(this);
                this.categoryDescription.put((String)lang, (CategoryDescription)desc);
            });
        }
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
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
}

