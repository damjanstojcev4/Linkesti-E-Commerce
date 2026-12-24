package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "categories")
public class Category extends BaseEntity {
    @Column(nullable = false, unique = true, length = 64, updatable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "size_policy", nullable = false, length = 16, updatable = false)
    private DimensionPolicy sizePolicy;

    @Enumerated(EnumType.STRING)
    @Column(name = "color_policy", nullable = false, length = 16, updatable = false)
    private DimensionPolicy colorPolicy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    protected Category() {}

    public Category(String code, DimensionPolicy sizePolicy, DimensionPolicy colorPolicy, Category parent) {
        this.code = DomainValues.code(code, 64, "Category code");
        this.sizePolicy = Objects.requireNonNull(sizePolicy, "Size policy");
        this.colorPolicy = Objects.requireNonNull(colorPolicy, "Color policy");
        this.parent = parent;
    }

    public void changeParent(Category parent) {
        this.parent = parent;
    }

    void validateDimensions(SizeOption size, ColorOption color) {
        sizePolicy.validate(size, "Size");
        colorPolicy.validate(color, "Color");
    }

    public String getCode() { return code; }
    public DimensionPolicy getSizePolicy() { return sizePolicy; }
    public DimensionPolicy getColorPolicy() { return colorPolicy; }
    public Category getParent() { return parent; }
}
