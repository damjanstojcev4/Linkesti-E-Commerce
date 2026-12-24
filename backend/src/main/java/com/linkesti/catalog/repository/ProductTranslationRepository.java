package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.Language;
import com.linkesti.catalog.model.ProductTranslation;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductTranslationRepository extends EntityRepository<ProductTranslation> {
    void flush();

    Optional<ProductTranslation> findByProduct_IdAndLanguage(UUID productId, Language language);

    Optional<ProductTranslation> findByLanguageAndSlug(Language language, String slug);
}
