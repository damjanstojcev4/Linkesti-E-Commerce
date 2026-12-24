package com.linkesti;

import com.linkesti.catalog.model.*;
import com.linkesti.catalog.repository.*;
import com.linkesti.inventory.model.*;
import com.linkesti.inventory.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PostgresRepositoryTest extends PostgresTestSupport {
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;
    @Autowired CategoryRepository categories;
    @Autowired CategoryTranslationRepository categoryTranslations;
    @Autowired ProductRepository products;
    @Autowired ProductTranslationRepository productTranslations;
    @Autowired ProductVariantRepository variants;
    @Autowired SizeOptionRepository sizes;
    @Autowired ColorOptionRepository colors;
    @Autowired InventoryLocationRepository locations;
    @Autowired InventoryBalanceRepository balances;
    @Autowired InventoryMovementRepository movements;

    @Test
    void exactIdentifiersAndSharedLegacySkusSurvivePagination() {
        var category = categories.save(new Category("SUITS", DimensionPolicy.REQUIRED, DimensionPolicy.REQUIRED, null));
        var navy = colors.save(new ColorOption("NAVY", "Темносина", "Navy", "#112244"));
        var size50 = sizes.save(new SizeOption("EU", "50", "50"));
        var size52 = sizes.save(new SizeOption("EU", "52", "52"));
        var price = new BigDecimal("12990.05");
        var suit = products.save(new Product(category, "SUIT-A", "004582", price));
        products.save(new Product(category, "SUIT-B", "004582", price));
        variants.save(new ProductVariant(suit, "SUIT-A-52", "004582", size52, navy));
        variants.save(new ProductVariant(suit, "SUIT-A-50", "004582", size50, navy));
        reload();

        var product = products.findByModelCode("SUIT-A").orElseThrow();
        assertThat(product.getCategory().getId()).isEqualTo(categories.findByCode("SUITS").orElseThrow().getId());
        var variant = variants.findBySku("SUIT-A-50").orElseThrow();
        assertThat(variant.getProduct().getId()).isEqualTo(product.getId());
        assertThat(variant.getPriceMkd()).isEqualTo(price);
        assertThat(variant.getSize().getId()).isEqualTo(sizes.findBySystemAndCode("EU", "50").orElseThrow().getId());
        assertThat(variant.getColor().getId()).isEqualTo(colors.findByCode("NAVY").orElseThrow().getId());
        assertThat(variants.findBySku("SUIT-A")).isEmpty();

        var first = PageRequest.of(0, 1);
        var second = first.next();
        var matches = products.findByOldSkuOrderByModelCodeAsc("004582", first);
        assertThat(matches.getTotalElements()).isEqualTo(2);
        assertThat(matches).extracting(Product::getModelCode).containsExactly("SUIT-A");
        assertThat(products.findByOldSkuOrderByModelCodeAsc("004582", second))
                .extracting(Product::getModelCode).containsExactly("SUIT-B");
        assertThat(products.findByCategory_IdOrderByModelCodeAsc(category.getId(), second))
                .extracting(Product::getModelCode).containsExactly("SUIT-B");
        assertThat(variants.findByOldSkuOrderBySkuAsc("004582", first))
                .extracting(ProductVariant::getSku).containsExactly("SUIT-A-50");
        assertThat(variants.findByOldSkuOrderBySkuAsc("004582", second))
                .extracting(ProductVariant::getSku).containsExactly("SUIT-A-52");
        assertThat(variants.findByOldSkuOrderBySkuAsc("4582", first)).isEmpty();
        assertThat(variants.findByProduct_IdOrderBySkuAsc(product.getId(), PageRequest.of(0, 10)))
                .extracting(ProductVariant::getSku).containsExactly("SUIT-A-50", "SUIT-A-52");
    }

    @Test
    void localizedSlugsAndLanguageLookupsAreScopedToTheirOwners() {
        var category = accessories();
        var product = products.save(new Product(category, "CLIP", null, BigDecimal.TEN));
        categoryTranslations.save(new CategoryTranslation(category, Language.MK, "Модни додатоци", "accessories"));
        categoryTranslations.save(new CategoryTranslation(category, Language.EN, "Accessories", "accessories"));
        productTranslations.save(new ProductTranslation(product, Language.MK, "Штипка", "clip", null));
        productTranslations.save(new ProductTranslation(product, Language.EN, "Clip", "clip", null));
        reload();

        assertThat(categoryTranslations.findByCategory_IdAndLanguage(category.getId(), Language.MK)
                .orElseThrow().getName()).isEqualTo("Модни додатоци");
        assertThat(categoryTranslations.findByLanguageAndSlug(Language.EN, "accessories")
                .orElseThrow().getName()).isEqualTo("Accessories");
        assertThat(productTranslations.findByProduct_IdAndLanguage(product.getId(), Language.EN)
                .orElseThrow().getName()).isEqualTo("Clip");
        assertThat(productTranslations.findByLanguageAndSlug(Language.MK, "clip")
                .orElseThrow().getName()).isEqualTo("Штипка");
    }

    @Test
    void balanceAndChronologicalHistoryAreIsolatedByLocationEvenWhenTimestampsTie() {
        var balance = stock();
        var variant = balance.getVariant();
        var other = balances.save(new InventoryBalance(variant, locations.save(new InventoryLocation("B", "B"))));
        movements.save(other.receive(10, null, null));
        var receipt = movements.save(balance.receive(5, null, null));
        var second = movements.save(balance.receive(2, null, null));
        var third = movements.save(balance.receive(1, null, null));
        em.flush();
        jdbc.update("update inventory_movements set created_at = ?::timestamptz where id = ?",
                "2025-01-01T00:00:00Z", receipt.getId());
        jdbc.update("update inventory_movements set created_at = ?::timestamptz where id in (?, ?)",
                "2025-01-02T00:00:00Z", second.getId(), third.getId());
        em.clear();

        var location = locations.findByCode("BITOLA").orElseThrow();
        var loaded = balances.findByVariant_IdAndLocation_Id(variant.getId(), location.getId()).orElseThrow();
        assertThat(loaded.getAvailable()).isEqualTo(8);
        assertThat(loaded.getVariant().getSize()).isNull();
        assertThat(loaded.getVariant().getColor()).isNull();
        var page = movements.findByBalance_IdOrderByCreatedAtAscIdAsc(loaded.getId(), PageRequest.of(0, 2));
        assertThat(page.getTotalElements()).isEqualTo(3);
        // PostgreSQL orders UUIDs by unsigned bytes, equivalent to canonical string order.
        var tied = java.util.stream.Stream.of(second.getId(), third.getId()).map(UUID::toString).sorted().toList();
        assertThat(page).extracting(m -> m.getId().toString()).containsExactly(receipt.getId().toString(), tied.getFirst());
        assertThat(movements.findByBalance_IdOrderByCreatedAtAscIdAsc(loaded.getId(), page.nextPageable()))
                .extracting(m -> m.getId().toString()).containsExactly(tied.getLast());
    }

    @Test
    void duplicateSkuAcrossProductsIsRejected() {
        var balance = stock();
        var product = products.save(new Product(balance.getVariant().getProduct().getCategory(), "OTHER", null, BigDecimal.ONE));
        variants.save(new ProductVariant(product, balance.getVariant().getSku(), null, null, null));
        assertThatThrownBy(em::flush).hasRootCauseInstanceOf(SQLException.class)
                .rootCause().extracting("SQLState").isEqualTo("23505");
    }

    @Test
    void duplicateBalanceForSameVariantAndLocationIsRejected() {
        var balance = stock();
        balances.save(new InventoryBalance(balance.getVariant(), balance.getLocation()));
        assertThatThrownBy(em::flush).hasRootCauseInstanceOf(SQLException.class)
                .rootCause().extracting("SQLState").isEqualTo("23505");
    }

    @Test
    void missingVariantIsRejectedByForeignKey() {
        var balance = stock();
        assertViolation("23503", "update inventory_balances set variant_id = ? where id = ?",
                UUID.randomUUID(), balance.getId());
    }

    @ParameterizedTest
    @CsvSource({"-1,0", "1,-1", "1,2"})
    void postgresEnforcesStockBounds(int onHand, int reserved) {
        var balance = stock();
        assertViolation("23514", "update inventory_balances set on_hand = ?, reserved = ? where id = ?",
                onHand, reserved, balance.getId());
    }

    @Test
    void postgresRejectsInvalidReceiptDelta() {
        var balance = stock();
        var receipt = movements.save(balance.receive(2, null, null));
        assertViolation("23514", "update inventory_movements set on_hand_delta = 0 where id = ?", receipt.getId());
    }

    @Test
    void staleBalanceUpdateFailsOptimisticLockCheck() {
        var balance = stock();
        em.flush();
        jdbc.update("update inventory_balances set version = version + 1 where id = ?", balance.getId());
        balance.receive(1, null, null);
        assertThatThrownBy(em::flush).isInstanceOf(OptimisticLockException.class);
    }

    private Category accessories() {
        return categories.save(new Category("ACCESSORIES", DimensionPolicy.FORBIDDEN, DimensionPolicy.FORBIDDEN, null));
    }

    private InventoryBalance stock() {
        var product = products.save(new Product(accessories(), "CLIP", null, BigDecimal.TEN));
        var variant = variants.save(new ProductVariant(product, "CLIP-01", null, null, null));
        var location = locations.save(new InventoryLocation("BITOLA", "Bitola"));
        return balances.save(new InventoryBalance(variant, location));
    }

    private void reload() {
        em.flush();
        em.clear();
    }

    private void assertViolation(String state, String sql, Object... args) {
        em.flush();
        assertThatThrownBy(() -> jdbc.update(sql, args))
                .isInstanceOf(DataIntegrityViolationException.class)
                .rootCause().extracting("SQLState").isEqualTo(state);
    }
}
