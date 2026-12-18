package com.linkesti;

import com.linkesti.catalog.model.*;
import com.linkesti.inventory.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {
    private final UUID staff = UUID.randomUUID();
    private final ColorOption navy = new ColorOption("navy", "Темносина", "Navy", "#112244");
    private final SizeOption size50 = new SizeOption("EU-SUIT", "50", "50");

    @Test
    void suitsRequireSizeAndColorAndShareProductPrice() {
        var category = new Category("suits", DimensionPolicy.REQUIRED, DimensionPolicy.REQUIRED, null);
        var product = new Product(category, "LNK-100", "4582", new BigDecimal("12990"));
        var first = new ProductVariant(product, "LNK-100-N-50", "4582", "001234", size50, navy);
        var second = new ProductVariant(product, "LNK-100-N-52", "4582", null,
                new SizeOption("EU-SUIT", "52", "52"), navy);
        assertEquals(first.getOldSku(), second.getOldSku());
        assertEquals("001234", first.getBarcode());
        assertEquals(new BigDecimal("12990.00"), first.getPriceMkd());
        product.changePrice(new BigDecimal("11990.50"));
        assertEquals(first.getPriceMkd(), second.getPriceMkd());
        assertThrows(IllegalArgumentException.class,
                () -> new ProductVariant(product, "LNK-100-N", null, null, null, navy));
        assertThrows(IllegalArgumentException.class,
                () -> new ProductVariant(product, "LNK-100-50", null, null, size50, null));
    }

    @Test
    void accessoriesCanHaveColorOnlyOrNoDimensions() {
        var category = new Category("accessories", DimensionPolicy.FORBIDDEN, DimensionPolicy.OPTIONAL, null);
        var tie = new Product(category, "TIE-1", "671", new BigDecimal("1490"));
        var variant = new ProductVariant(tie, "TIE-1-N", "671", null, null, navy);
        assertNull(variant.getSize());
        assertSame(navy, variant.getColor());
        var clip = new Product(category, "CLIP-1", null, new BigDecimal("990"));
        assertNull(new ProductVariant(clip, "CLIP-1", null, null, null, null).getColor());
        assertThrows(IllegalArgumentException.class,
                () -> new ProductVariant(tie, "INVALID", null, null, size50, navy));
    }

    @Test
    void inventoryReservationProtectsPhysicalStockAndTracksMovements() {
        var balance = balance();
        UUID order = UUID.randomUUID();
        var receipt = balance.receive(10, "Opening stock", staff);
        assertEquals(10, receipt.getOnHandDelta());
        var reservation = balance.reserve(3, order);
        assertEquals(InventoryMovementType.ONLINE_RESERVATION, reservation.getType());
        assertEquals(7, balance.getAvailable());
        assertThrows(IllegalStateException.class, () -> balance.sellInStore(8, UUID.randomUUID(), staff));
        assertEquals(10, balance.getOnHand());
        assertEquals(3, balance.getReserved());
        balance.sellInStore(2, UUID.randomUUID(), staff);
        balance.dispatch(2, order, staff);
        assertEquals(6, balance.getOnHand());
        assertEquals(1, balance.getReserved());
        assertEquals(5, balance.getAvailable());
        balance.release(1, order);
        balance.returnToStock(1, UUID.randomUUID(), staff);
        assertEquals(7, balance.getAvailable());
        assertThrows(IllegalStateException.class, () -> balance.release(1, order));
    }

    @Test
    void invalidOperationsDoNotMutateBalance() {
        var balance = balance();
        balance.receive(5, null, staff);
        balance.reserve(2, UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> balance.adjust(1, " ", staff));
        assertThrows(IllegalStateException.class, () -> balance.adjust(-4, "Count", staff));
        assertThrows(IllegalArgumentException.class, () -> balance.receive(0, null, staff));
        assertEquals(5, balance.getOnHand());
        assertEquals(2, balance.getReserved());
        assertThrows(IllegalArgumentException.class, () -> balance.receive(1, "x".repeat(501), staff));
        assertEquals(5, balance.getOnHand());
        balance.getVariant().archive();
        assertThrows(IllegalStateException.class, () -> balance.reserve(1, UUID.randomUUID()));
        assertThrows(IllegalStateException.class, () -> balance.sellInStore(1, UUID.randomUUID(), staff));
    }

    @Test
    void pricesRejectNegativeAndFractionalValuesBeyondTwoDecimals() {
        var category = new Category("ties", DimensionPolicy.FORBIDDEN, DimensionPolicy.OPTIONAL, null);
        assertThrows(IllegalArgumentException.class,
                () -> new Product(category, "TIE-1", null, new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(category, "TIE-1", null, new BigDecimal("1.999")));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(category, "TIE-1", null, new BigDecimal("1000000000000.00")));
    }

    private InventoryBalance balance() {
        var category = new Category("ties", DimensionPolicy.FORBIDDEN, DimensionPolicy.OPTIONAL, null);
        var product = new Product(category, "TIE-1", "671", new BigDecimal("1490"));
        var variant = new ProductVariant(product, "TIE-1-N", "671", null, null, navy);
        return new InventoryBalance(variant, new InventoryLocation("BITOLA", "Bitola store"));
    }
}
