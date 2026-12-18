package com.linkesti.inventory.model;

import com.linkesti.catalog.model.ProductVariant;
import com.linkesti.shared.model.BaseEntity;
import com.linkesti.shared.model.DomainValues;
import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "inventory_balances", uniqueConstraints =
        @UniqueConstraint(name = "uq_inventory_variant_location", columnNames = {"variant_id", "location_id"}))
public class InventoryBalance extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false, updatable = false)
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false, updatable = false)
    private InventoryLocation location;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "on_hand", nullable = false)
    private int onHand;

    @Column(nullable = false)
    private int reserved;

    protected InventoryBalance() {}

    public InventoryBalance(ProductVariant variant, InventoryLocation location) {
        this.variant = Objects.requireNonNull(variant, "Variant");
        this.location = Objects.requireNonNull(location, "Location");
    }

    public InventoryMovement receive(int quantity, String reason, UUID actorId) {
        return change(InventoryMovementType.RECEIPT, positive(quantity), 0, reason, actorId, null);
    }

    public InventoryMovement sellInStore(int quantity, UUID saleId, UUID actorId) {
        requireActive();
        return change(InventoryMovementType.POS_SALE, -positive(quantity), 0, null,
                Objects.requireNonNull(actorId, "Staff actor"), Objects.requireNonNull(saleId, "Sale ID"));
    }

    public InventoryMovement reserve(int quantity, UUID orderId) {
        requireActive();
        return change(InventoryMovementType.ONLINE_RESERVATION, 0, positive(quantity), null, null,
                Objects.requireNonNull(orderId, "Order ID"));
    }

    public InventoryMovement release(int quantity, UUID orderId) {
        return change(InventoryMovementType.ONLINE_RELEASE, 0, -positive(quantity), null, null,
                Objects.requireNonNull(orderId, "Order ID"));
    }

    public InventoryMovement dispatch(int quantity, UUID orderId, UUID actorId) {
        int q = positive(quantity);
        return change(InventoryMovementType.ONLINE_DISPATCH, -q, -q, null,
                Objects.requireNonNull(actorId, "Staff actor"), Objects.requireNonNull(orderId, "Order ID"));
    }

    public InventoryMovement returnToStock(int quantity, UUID returnId, UUID actorId) {
        return change(InventoryMovementType.CUSTOMER_RETURN, positive(quantity), 0, null,
                Objects.requireNonNull(actorId, "Staff actor"), Objects.requireNonNull(returnId, "Return ID"));
    }

    public InventoryMovement adjust(int delta, String reason, UUID actorId) {
        if (delta == 0) {
            throw new IllegalArgumentException("Adjustment must change stock");
        }
        return change(InventoryMovementType.ADJUSTMENT, delta, 0,
                DomainValues.requiredText(reason, 500, "Adjustment reason"),
                Objects.requireNonNull(actorId, "Staff actor"), null);
    }

    // A future transactional service must persist this movement with the changed balance.
    private InventoryMovement change(InventoryMovementType type, int onHandDelta, int reservedDelta,
                                     String reason, UUID actorId, UUID referenceId) {
        int nextOnHand = Math.addExact(onHand, onHandDelta);
        int nextReserved = Math.addExact(reserved, reservedDelta);
        if (nextOnHand < 0 || nextReserved < 0 || nextReserved > nextOnHand) {
            throw new IllegalStateException("Operation exceeds available or reserved stock");
        }
        InventoryMovement movement = new InventoryMovement(this, type, onHandDelta, reservedDelta,
                nextOnHand, nextReserved, reason, actorId, referenceId);
        onHand = nextOnHand;
        reserved = nextReserved;
        return movement;
    }

    private void requireActive() {
        if (!variant.isActive()) {
            throw new IllegalStateException("Archived variants cannot be sold or reserved");
        }
    }

    private static int positive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return quantity;
    }

    public ProductVariant getVariant() { return variant; }
    public InventoryLocation getLocation() { return location; }
    public int getOnHand() { return onHand; }
    public int getReserved() { return reserved; }
    public int getAvailable() { return onHand - reserved; }
    public long getVersion() { return version; }
}
