package com.linkesti.catalog.service;

import com.linkesti.catalog.model.*;
import com.linkesti.catalog.repository.*;
import com.linkesti.shared.model.DomainValues;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.linkesti.catalog.service.CatalogChecks.*;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categories;
    private final CategoryTranslationRepository translations;

    public CategoryService(CategoryRepository categories,
                           CategoryTranslationRepository translations) {
        this.categories = categories;
        this.translations = translations;
    }

    public record Details(UUID id, String code, DimensionPolicy sizePolicy,
                          DimensionPolicy colorPolicy, UUID parentId) {
        static Details from(Category item) {
            return new Details(item.getId(), item.getCode(), item.getSizePolicy(),
                    item.getColorPolicy(), idOf(item.getParent()));
        }
    }

    public record Text(String name, String slug) {}

    @Transactional
    public Details create(String code, DimensionPolicy size, DimensionPolicy color, UUID parentId,
                          Map<Language, Text> localized) {
        required(localized, "Translations");
        var item = new Category(code, required(size, "Size policy"), required(color, "Color policy"),
                parentId == null ? null : category(parentId));
        categories.save(item);
        localized.forEach((language, text) -> translations.save(newText(item, language, text)));
        categories.flush();
        return Details.from(item);
    }

    public Details get(UUID id) {
        return Details.from(category(id));
    }

    public Details byCode(String code) {
        return Details.from(found(categories.findByCode(DomainValues.code(code, 64, "Category code")), "Category"));
    }

    public Page<Details> list(int page, int size) {
        return categories.findAll(PageRequest.of(page, size, Sort.by("code"))).map(Details::from);
    }

    @Transactional
    public Details changeParent(UUID id, UUID parentId) {
        categories.lockHierarchy();
        var item = category(id);
        var parent = parentId == null ? null : category(parentId);
        Set<UUID> visited = new HashSet<>();
        visited.add(id);
        for (var node = parent; node != null; node = node.getParent()) {
            if (!visited.add(node.getId())) throw new IllegalArgumentException("Category cycle");
        }
        item.changeParent(parent);
        categories.flush();
        return Details.from(item);
    }

    public Optional<Text> translation(UUID id, Language language) {
        category(id);
        return translations.findByCategory_IdAndLanguage(id, required(language, "Language"))
                .map(text -> new Text(text.getName(), text.getSlug()));
    }

    @Transactional
    public void putTranslation(UUID id, Language language, Text text) {
        var item = category(id);
        required(text, "Translation");
        translations.findByCategory_IdAndLanguage(id, required(language, "Language"))
                .ifPresentOrElse(existing -> existing.rename(text.name(), text.slug()),
                        () -> translations.save(newText(item, language, text)));
        translations.flush();
    }

    private CategoryTranslation newText(Category item, Language language, Text text) {
        required(text, "Translation");
        return new CategoryTranslation(item, required(language, "Language"), text.name(), text.slug());
    }

    private Category category(UUID id) {
        return found(categories.findById(id), "Category");
    }
}
