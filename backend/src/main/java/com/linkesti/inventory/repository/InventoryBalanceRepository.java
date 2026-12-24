package com.linkesti.inventory.repository;

import com.linkesti.inventory.model.InventoryBalance;
import com.linkesti.shared.repository.EntityRepository;

import java.util.Optional;
import java.util.UUID;

public interface InventoryBalanceRepository extends EntityRepository<InventoryBalance> {
    Optional<InventoryBalance> findByVariant_IdAndLocation_Id(UUID variantId, UUID locationId);
}
