package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.Product;
import com.linkesti.shared.repository.EntityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends EntityRepository<Product> {
    void flush();

    Page<Product> findAll(Pageable pageable);

    Optional<Product> findByModelCode(String modelCode);

    Page<Product> findByOldSkuOrderByModelCodeAsc(String oldSku, Pageable pageable);

    Page<Product> findByCategory_IdOrderByModelCodeAsc(UUID categoryId, Pageable pageable);
}
