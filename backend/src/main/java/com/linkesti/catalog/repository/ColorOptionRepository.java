package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.ColorOption;
import com.linkesti.shared.repository.EntityRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface ColorOptionRepository extends EntityRepository<ColorOption> {
    void flush();

    Page<ColorOption> findAll(Pageable pageable);

    Optional<ColorOption> findByCode(String code);
}
