package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "products", indexes = @Index(name = "idx_products_old_sku", columnList = "old_sku"))
public class Product extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false, updatable = false)
    private Category category;

    @Column(name = "model_code", nullable = false, unique = true, length = 64, updatable = false)
    private String modelCode;

    // Intentionally non-unique: a legacy code can refer to several models or variants.
    @Column(name = "old_sku", length = 128)
    private String oldSku;

    @Column(name = "price_mkd", nullable = false, precision = 14, scale = 2)
    private BigDecimal priceMkd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ProductStatus status = ProductStatus.DRAFT;

    protected Product() {}

    public Product(Category category, String modelCode, String oldSku, BigDecimal priceMkd) {
        this.category = Objects.requireNonNull(category, "Category");
        this.modelCode = DomainValues.code(modelCode, 64, "Model code");
        changeOldSku(oldSku);
        changePrice(priceMkd);
    }

    public void changeOldSku(String oldSku) {
        this.oldSku = DomainValues.optionalText(oldSku, 128, "Old SKU");
    }

    public void changePrice(BigDecimal price) { this.priceMkd = DomainValues.mkd(price); }

    // Publishing is a later service responsibility (translations, active variants and images).
    public Category getCategory() { return category; }
    public String getModelCode() { return modelCode; }
    public String getOldSku() { return oldSku; }
    public BigDecimal getPriceMkd() { return priceMkd; }
    public ProductStatus getStatus() { return status; }
}
