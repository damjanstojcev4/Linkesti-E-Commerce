package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "product_translations", uniqueConstraints = {
        @UniqueConstraint(name = "uq_product_language", columnNames = {"product_id", "language"}),
        @UniqueConstraint(name = "uq_product_slug_language", columnNames = {"language", "slug"})
})
public class ProductTranslation extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2, updatable = false)
    private Language language;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 220)
    private String slug;

    @Column(length = 10000)
    private String description;

    protected ProductTranslation() {}

    public ProductTranslation(Product product, Language language, String name, String slug, String description) {
        this.product = Objects.requireNonNull(product, "Product");
        this.language = Objects.requireNonNull(language, "Language");
        update(name, slug, description);
    }

    public void update(String name, String slug, String description) {
        String nextName = DomainValues.requiredText(name, 200, "Product name");
        String nextSlug = DomainValues.requiredText(slug, 220, "Product slug");
        String nextDescription = DomainValues.optionalText(description, 10000, "Product description");
        this.name = nextName;
        this.slug = nextSlug;
        this.description = nextDescription;
    }

    public Product getProduct() { return product; }
    public Language getLanguage() { return language; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
}
