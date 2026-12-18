package com.linkesti.inventory.model;

import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "inventory_movements", indexes = {
        @Index(name = "idx_movements_balance_created", columnList = "balance_id,created_at"),
        @Index(name = "idx_movements_reference", columnList = "reference_id")
})
public class InventoryMovement extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "balance_id", nullable = false, updatable = false)
    private InventoryBalance balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32, updatable = false)
    private InventoryMovementType type;

    @Column(name = "on_hand_delta", nullable = false, updatable = false)
    private int onHandDelta;

    @Column(name = "reserved_delta", nullable = false, updatable = false)
    private int reservedDelta;

    @Column(name = "resulting_on_hand", nullable = false, updatable = false)
    private int resultingOnHand;

    @Column(name = "resulting_reserved", nullable = false, updatable = false)
    private int resultingReserved;

    @Column(length = 500, updatable = false)
    private String reason;

    // FKs to staff and order/sale records will be added with those modules.
    @Column(name = "actor_id", updatable = false)
    private UUID actorId;

    @Column(name = "reference_id", updatable = false)
    private UUID referenceId;

    protected InventoryMovement() {}

    InventoryMovement(InventoryBalance balance, InventoryMovementType type, int onHandDelta, int reservedDelta,
                      int resultingOnHand, int resultingReserved, String reason, UUID actorId, UUID referenceId) {
        this.balance = balance;
        this.type = type;
        this.onHandDelta = onHandDelta;
        this.reservedDelta = reservedDelta;
        this.resultingOnHand = resultingOnHand;
        this.resultingReserved = resultingReserved;
        this.reason = DomainValues.optionalText(reason, 500, "Movement reason");
        this.actorId = actorId;
        this.referenceId = referenceId;
    }

    public InventoryBalance getBalance() { return balance; }
    public InventoryMovementType getType() { return type; }
    public int getOnHandDelta() { return onHandDelta; }
    public int getReservedDelta() { return reservedDelta; }
    public int getResultingOnHand() { return resultingOnHand; }
    public int getResultingReserved() { return resultingReserved; }
    public String getReason() { return reason; }
    public UUID getActorId() { return actorId; }
    public UUID getReferenceId() { return referenceId; }
}
