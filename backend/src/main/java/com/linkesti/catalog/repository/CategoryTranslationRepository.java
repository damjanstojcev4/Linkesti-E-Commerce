package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.Language;
import com.linkesti.catalog.model.CategoryTranslation;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoryTranslationRepository extends EntityRepository<CategoryTranslation> {
    void flush();

    Optional<CategoryTranslation> findByCategory_IdAndLanguage(UUID categoryId, Language language);

    Optional<CategoryTranslation> findByLanguageAndSlug(Language language, String slug);
}
