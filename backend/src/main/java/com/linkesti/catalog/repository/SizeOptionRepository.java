package com.linkesti.catalog.repository;

import com.linkesti.catalog.model.SizeOption;
import com.linkesti.shared.repository.EntityRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface SizeOptionRepository extends EntityRepository<SizeOption> {
    void flush();

    Page<SizeOption> findAll(Pageable pageable);

    Optional<SizeOption> findBySystemAndCode(String system, String code);
}
