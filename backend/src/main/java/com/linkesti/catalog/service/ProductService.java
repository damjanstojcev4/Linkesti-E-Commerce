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
public class ProductService {
    private final ProductRepository products;
    private final ProductTranslationRepository translations;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products,
                          ProductTranslationRepository translations,
                          CategoryRepository categories) {
        this.products = products;
        this.translations = translations;
        this.categories = categories;
    }

    public record Details(UUID id, String modelCode, UUID categoryId, BigDecimal priceMkd,
                          String oldSku, ProductStatus status) {
        static Details from(Product item) {
            return new Details(item.getId(), item.getModelCode(), item.getCategory().getId(),
                    item.getPriceMkd(), item.getOldSku(), item.getStatus());
        }
    }

    public record Text(String name, String slug, String description) {}

    @Transactional
    public Details create(UUID categoryId, String modelCode, String oldSku, BigDecimal priceMkd,
                          Map<Language, Text> localized) {
        required(localized, "Translations");
        var item = new Product(found(categories.findById(categoryId), "Category"), modelCode, oldSku, priceMkd);
        products.save(item);
        localized.forEach((language, text) -> translations.save(newText(item, language, text)));
        products.flush();
        return Details.from(item);
    }

    public Details get(UUID id) {
        return Details.from(product(id));
    }

    public Details byModelCode(String code) {
        return Details.from(found(products.findByModelCode(DomainValues.code(code, 64, "Product code")), "Product"));
    }

    public Page<Details> list(int page, int size) {
        return products.findAll(PageRequest.of(page, size, Sort.by("modelCode"))).map(Details::from);
    }

    @Transactional
    public Details changePrice(UUID id, BigDecimal priceMkd) {
        var item = product(id);
        item.changePrice(priceMkd);
        products.flush();
        return Details.from(item);
    }

    public Optional<Text> translation(UUID id, Language language) {
        product(id);
        return translations.findByProduct_IdAndLanguage(id, required(language, "Language"))
                .map(text -> new Text(text.getName(), text.getSlug(), text.getDescription()));
    }

    @Transactional
    public void putTranslation(UUID id, Language language, Text text) {
        var item = product(id);
        required(text, "Translation");
        translations.findByProduct_IdAndLanguage(id, required(language, "Language"))
                .ifPresentOrElse(existing -> existing.update(text.name(), text.slug(), text.description()),
                        () -> translations.save(newText(item, language, text)));
        translations.flush();
    }

    private ProductTranslation newText(Product item, Language language, Text text) {
        required(text, "Translation");
        return new ProductTranslation(item, required(language, "Language"), text.name(), text.slug(), text.description());
    }

    private Product product(UUID id) {
        return found(products.findById(id), "Product");
    }
}
