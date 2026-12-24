package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.ProductVariant;
import com.linkesti.shared.repository.EntityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface ProductVariantRepository extends EntityRepository<ProductVariant> {
    Optional<ProductVariant> findBySku(String sku);

    Page<ProductVariant> findByOldSkuOrderBySkuAsc(String oldSku, Pageable pageable);

    Page<ProductVariant> findByProduct_IdOrderBySkuAsc(UUID productId, Pageable pageable);
}
