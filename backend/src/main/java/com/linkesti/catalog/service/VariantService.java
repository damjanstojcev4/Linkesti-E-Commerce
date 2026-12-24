package com.linkesti.catalog.service;

import com.linkesti.catalog.model.*;
import com.linkesti.catalog.repository.*;
import com.linkesti.shared.model.DomainValues;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.math.BigDecimal;

import static com.linkesti.catalog.service.CatalogChecks.*;

@Service
@Transactional(readOnly = true)
public class VariantService {
    private final ProductVariantRepository variants;
    private final ProductRepository products;
    private final SizeOptionRepository sizes;
    private final ColorOptionRepository colors;

    public VariantService(ProductVariantRepository variants,
                          ProductRepository products,
                          SizeOptionRepository sizes,
                          ColorOptionRepository colors) {
        this.variants = variants;
        this.products = products;
        this.sizes = sizes;
        this.colors = colors;
    }

    public record Details(UUID id, UUID productId, String sku, String oldSku, UUID sizeId,
                          UUID colorId, boolean active, BigDecimal priceMkd) {
        static Details from(ProductVariant item) {
            return new Details(item.getId(), item.getProduct().getId(), item.getSku(), item.getOldSku(),
                    idOf(item.getSize()), idOf(item.getColor()), item.isActive(), item.getPriceMkd());
        }
    }

    @Transactional
    public Details create(UUID productId, String sku, String oldSku, UUID sizeId, UUID colorId) {
        var product = found(products.findById(productId), "Product");
        var size = sizeId == null ? null : found(sizes.findById(sizeId), "Size");
        var color = colorId == null ? null : found(colors.findById(colorId), "Color");
        var item = variants.save(new ProductVariant(product, sku, oldSku, size, color));
        variants.flush();
        return Details.from(item);
    }

    public Details get(UUID id) {
        return Details.from(found(variants.findById(id), "Variant"));
    }

    public Details bySku(String sku) {
        return Details.from(found(variants.findBySku(DomainValues.code(sku, 80, "SKU")), "Variant"));
    }

    public Page<Details> forProduct(UUID productId, int page, int size) {
        found(products.findById(productId), "Product");
        return variants.findByProduct_IdOrderBySkuAsc(productId, PageRequest.of(page, size))
                .map(Details::from);
    }

    @Transactional
    public Details archive(UUID id) {
        var item = found(variants.findById(id), "Variant");
        item.archive();
        variants.flush();
        return Details.from(item);
    }
}
