package com.linkesti.shared.repository;

import com.linkesti.shared.model.BaseEntity;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

import java.util.Optional;
import java.util.UUID;

@NoRepositoryBean
public interface EntityRepository<T extends BaseEntity> extends Repository<T, UUID> {
    <S extends T> S save(S entity);

    Optional<T> findById(UUID id);
}
