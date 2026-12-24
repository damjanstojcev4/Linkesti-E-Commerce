package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.Category;
import com.linkesti.shared.repository.EntityRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends EntityRepository<Category> {
    void flush();

    // Serialize hierarchy edits before reading ancestors under PostgreSQL READ COMMITTED.
    @Modifying
    @Query(value = "lock table categories in share row exclusive mode", nativeQuery = true)
    void lockHierarchy();

    Page<Category> findAll(Pageable pageable);

    Optional<Category> findByCode(String code);
}
