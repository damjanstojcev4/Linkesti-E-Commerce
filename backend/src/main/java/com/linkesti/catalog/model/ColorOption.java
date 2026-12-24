package com.linkesti.catalog.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "color_options")
public class ColorOption extends BaseEntity {
    @Column(nullable = false, unique = true, length = 48, updatable = false)
    private String code;

    @Column(name = "name_mk", nullable = false, length = 80)
    private String nameMk;

    @Column(name = "name_en", length = 80)
    private String nameEn;

    @Column(name = "hex_code", length = 7)
    private String hexCode;

    protected ColorOption() {}

    public ColorOption(String code, String nameMk, String nameEn, String hexCode) {
        this.code = DomainValues.code(code, 48, "Color code");
        update(nameMk, nameEn, hexCode);
    }

    public void update(String nameMk, String nameEn, String hexCode) {
        String nextMk = DomainValues.requiredText(nameMk, 80, "Macedonian color name");
        String nextEn = DomainValues.optionalText(nameEn, 80, "English color name");
        if (hexCode != null && !hexCode.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("Color hex code must be #RRGGBB");
        }
        this.nameMk = nextMk;
        this.nameEn = nextEn;
        this.hexCode = hexCode == null ? null : hexCode.toUpperCase(Locale.ROOT);
    }

    public String getCode() { return code; }
    public String getNameMk() { return nameMk; }
    public String getNameEn() { return nameEn; }
    public String getHexCode() { return hexCode; }
}
