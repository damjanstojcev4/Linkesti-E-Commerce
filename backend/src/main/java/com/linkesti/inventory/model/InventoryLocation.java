package com.linkesti.inventory.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;

@Entity
@Table(name = "inventory_locations")
public class InventoryLocation extends BaseEntity {
    @Column(nullable = false, unique = true, length = 48, updatable = false)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    protected InventoryLocation() {}

    public InventoryLocation(String code, String name) {
        this.code = DomainValues.code(code, 48, "Location code");
        this.name = DomainValues.requiredText(name, 120, "Location name");
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
