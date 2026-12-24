package com.linkesti.catalog.service;

import com.linkesti.catalog.repository.*;
import com.linkesti.shared.model.DomainValues;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.linkesti.catalog.service.CatalogChecks.*;

@Service
@Transactional(readOnly = true)
public class LegacySkuService {
    private final ProductRepository products;
    private final ProductVariantRepository variants;

    public LegacySkuService(ProductRepository products,
                            ProductVariantRepository variants) {
        this.products = products;
        this.variants = variants;
    }

    public record Matches(Page<ProductService.Details> products, Page<VariantService.Details> variants) {
        public boolean ambiguous() {
            return products.getTotalElements() + variants.getTotalElements() > 1;
        }
    }

    @Transactional(readOnly = true, isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Matches lookup(String oldSku, int page, int size) {
        String key = DomainValues.requiredText(oldSku, 128, "Old SKU");
        var request = PageRequest.of(page, size);
        return new Matches(products.findByOldSkuOrderByModelCodeAsc(key, request).map(ProductService.Details::from),
                variants.findByOldSkuOrderBySkuAsc(key, request).map(VariantService.Details::from));
    }

    @Transactional
    public void assignProduct(UUID id, String oldSku) {
        found(products.findById(id), "Product").changeOldSku(DomainValues.requiredText(oldSku, 128, "Old SKU"));
        products.flush();
    }

    @Transactional
    public void assignVariant(UUID id, String oldSku) {
        found(variants.findById(id), "Variant").changeOldSku(DomainValues.requiredText(oldSku, 128, "Old SKU"));
        variants.flush();
    }
}
