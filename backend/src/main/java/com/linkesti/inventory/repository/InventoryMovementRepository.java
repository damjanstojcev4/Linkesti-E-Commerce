package com.linkesti.inventory.repository;

import com.linkesti.inventory.model.InventoryMovement;
import com.linkesti.shared.repository.EntityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface InventoryMovementRepository extends EntityRepository<InventoryMovement> {
    Page<InventoryMovement> findByBalance_IdOrderByCreatedAtAscIdAsc(UUID balanceId, Pageable pageable);
}
