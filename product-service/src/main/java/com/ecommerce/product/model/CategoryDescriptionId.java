package com.ecommerce.product.model;

import java.io.Serializable;
import java.util.Objects;

public class CategoryDescriptionId implements Serializable {

    private String langCode;
    private Long category;

    public CategoryDescriptionId() {}

    public CategoryDescriptionId(String langCode, Long category) {
        this.langCode = langCode;
        this.category = category;
    }

    public String getLangCode() {
        return langCode;
    }

    public void setLangCode(String langCode) {
        this.langCode = langCode;
    }

    public Long getCategory() {
        return category;
    }

    public void setCategory(Long category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoryDescriptionId that = (CategoryDescriptionId) o;
        return Objects.equals(langCode, that.langCode)
            && Objects.equals(category, that.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(langCode, category);
    }

    @Override
    public String toString() {
        return "CategoryDescriptionId{" +
            "langCode='" + langCode + '\'' +
            ", category=" + category +
            '}';
    }
}