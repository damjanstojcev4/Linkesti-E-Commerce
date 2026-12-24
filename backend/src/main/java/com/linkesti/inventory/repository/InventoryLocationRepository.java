package com.linkesti.inventory.repository;

import com.linkesti.inventory.model.InventoryLocation;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;

public interface InventoryLocationRepository extends EntityRepository<InventoryLocation> {
    Optional<InventoryLocation> findByCode(String code);
}
