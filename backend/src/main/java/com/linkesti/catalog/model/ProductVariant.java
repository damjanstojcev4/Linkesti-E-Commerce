package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "product_variants", indexes = {
        @Index(name = "idx_variants_old_sku", columnList = "old_sku"),
        @Index(name = "idx_variants_product", columnList = "product_id")
})
public class ProductVariant extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Column(nullable = false, unique = true, length = 80, updatable = false)
    private String sku;

    // Multiple variants can intentionally share a historical identifier.
    @Column(name = "old_sku", length = 128)
    private String oldSku;

    @Column(unique = true, length = 64)
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "size_id", updatable = false)
    private SizeOption size;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id", updatable = false)
    private ColorOption color;

    @Column(nullable = false)
    private boolean active = true;

    protected ProductVariant() {}

    public ProductVariant(Product product, String sku, String oldSku, String barcode,
                          SizeOption size, ColorOption color) {
        this.product = Objects.requireNonNull(product, "Product");
        this.sku = DomainValues.code(sku, 80, "SKU");
        product.getCategory().validateDimensions(size, color);
        this.size = size;
        this.color = color;
        changeOldSku(oldSku);
        changeBarcode(barcode);
    }

    public void changeOldSku(String oldSku) {
        this.oldSku = DomainValues.optionalText(oldSku, 128, "Old SKU");
    }

    public void changeBarcode(String barcode) {
        this.barcode = DomainValues.optionalText(barcode, 64, "Barcode");
    }

    public void archive() { active = false; }

    public Product getProduct() { return product; }
    public String getSku() { return sku; }
    public String getOldSku() { return oldSku; }
    public String getBarcode() { return barcode; }
    public SizeOption getSize() { return size; }
    public ColorOption getColor() { return color; }
    public boolean isActive() { return active; }
    public BigDecimal getPriceMkd() { return product.getPriceMkd(); }
}
