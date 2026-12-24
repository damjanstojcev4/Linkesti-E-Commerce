package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.ColorOption;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;

public interface ColorOptionRepository extends EntityRepository<ColorOption> {
    Optional<ColorOption> findByCode(String code);
}
