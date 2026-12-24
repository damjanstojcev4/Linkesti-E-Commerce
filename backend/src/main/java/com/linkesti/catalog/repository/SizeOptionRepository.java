package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.SizeOption;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;

public interface SizeOptionRepository extends EntityRepository<SizeOption> {
    Optional<SizeOption> findBySystemAndCode(String system, String code);
}
