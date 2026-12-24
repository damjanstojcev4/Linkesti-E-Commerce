package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.Category;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;

public interface CategoryRepository extends EntityRepository<Category> {
    Optional<Category> findByCode(String code);
}
