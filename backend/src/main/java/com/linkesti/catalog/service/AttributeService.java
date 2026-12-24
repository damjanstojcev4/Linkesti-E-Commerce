package com.linkesti.catalog.service;

import com.linkesti.catalog.model.*;
import com.linkesti.catalog.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.linkesti.catalog.service.CatalogChecks.*;

@Service
@Transactional(readOnly = true)
public class AttributeService {
    private final SizeOptionRepository sizes;
    private final ColorOptionRepository colors;

    public AttributeService(SizeOptionRepository sizes,
                            ColorOptionRepository colors) {
        this.sizes = sizes;
        this.colors = colors;
    }

    public record Size(UUID id, String system, String code, String label) {
        static Size from(SizeOption item) {
            return new Size(item.getId(), item.getSystem(), item.getCode(), item.getLabel());
        }
    }

    public record Color(UUID id, String code, String nameMk, String nameEn, String hexCode) {
        static Color from(ColorOption item) {
            return new Color(item.getId(), item.getCode(), item.getNameMk(), item.getNameEn(), item.getHexCode());
        }
    }

    @Transactional
    public Size createSize(String system, String code, String label) {
        var item = sizes.save(new SizeOption(system, code, label));
        sizes.flush();
        return Size.from(item);
    }

    @Transactional
    public Size relabelSize(UUID id, String label) {
        var item = found(sizes.findById(id), "Size");
        item.relabel(label);
        sizes.flush();
        return Size.from(item);
    }

    public Size size(UUID id) {
        return Size.from(found(sizes.findById(id), "Size"));
    }

    public Page<Size> sizes(int page, int size) {
        return sizes.findAll(PageRequest.of(page, size, Sort.by("system", "code"))).map(Size::from);
    }

    @Transactional
    public Color createColor(String code, String nameMk, String nameEn, String hexCode) {
        var item = colors.save(new ColorOption(code, nameMk, nameEn, hexCode));
        colors.flush();
        return Color.from(item);
    }

    @Transactional
    public Color updateColor(UUID id, String nameMk, String nameEn, String hexCode) {
        var item = found(colors.findById(id), "Color");
        item.update(nameMk, nameEn, hexCode);
        colors.flush();
        return Color.from(item);
    }

    public Color color(UUID id) {
        return Color.from(found(colors.findById(id), "Color"));
    }

    public Page<Color> colors(int page, int size) {
        return colors.findAll(PageRequest.of(page, size, Sort.by("code"))).map(Color::from);
    }
}
