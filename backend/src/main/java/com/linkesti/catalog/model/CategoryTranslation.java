package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "category_translations", uniqueConstraints = {
        @UniqueConstraint(name = "uq_category_language", columnNames = {"category_id", "language"}),
        @UniqueConstraint(name = "uq_category_slug_language", columnNames = {"language", "slug"})
})
public class CategoryTranslation extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false, updatable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2, updatable = false)
    private Language language;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 180)
    private String slug;

    protected CategoryTranslation() {}

    public CategoryTranslation(Category category, Language language, String name, String slug) {
        this.category = Objects.requireNonNull(category, "Category");
        this.language = Objects.requireNonNull(language, "Language");
        rename(name, slug);
    }

    public void rename(String name, String slug) {
        String nextName = DomainValues.requiredText(name, 160, "Category name");
        String nextSlug = DomainValues.requiredText(slug, 180, "Category slug");
        this.name = nextName;
        this.slug = nextSlug;
    }

    public Category getCategory() { return category; }
    public Language getLanguage() { return language; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
}
