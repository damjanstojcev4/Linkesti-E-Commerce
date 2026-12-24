package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;

@Entity
@Table(name = "size_options", uniqueConstraints =
        @UniqueConstraint(name = "uq_size_system_code", columnNames = {"size_system", "code"}))
public class SizeOption extends BaseEntity {
    @Column(name = "size_system", nullable = false, length = 40, updatable = false)
    private String system;

    @Column(nullable = false, length = 32, updatable = false)
    private String code;

    @Column(nullable = false, length = 64)
    private String label;

    protected SizeOption() {}

    public SizeOption(String system, String code, String label) {
        this.system = DomainValues.code(system, 40, "Size system");
        this.code = DomainValues.code(code, 32, "Size code");
        relabel(label);
    }

    public void relabel(String label) {
        this.label = DomainValues.requiredText(label, 64, "Size label");
    }

    public String getSystem() { return system; }
    public String getCode() { return code; }
    public String getLabel() { return label; }
}
