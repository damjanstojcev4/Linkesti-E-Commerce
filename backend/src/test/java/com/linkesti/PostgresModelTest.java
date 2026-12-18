package com.linkesti;

import com.linkesti.catalog.model.*;
import com.linkesti.inventory.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "LINKESTI_TEST_DB_URL", matches = ".+")
@Transactional
class PostgresModelTest {
    @Autowired
    private EntityManager entityManager;

    @DynamicPropertySource
    static void testDatabase(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("LINKESTI_TEST_DB_URL"));
        properties.add("spring.datasource.username", () -> System.getenv("LINKESTI_TEST_DB_USER"));
        properties.add("spring.datasource.password", () -> System.getenv("LINKESTI_TEST_DB_PASSWORD"));
    }

    @Test
    void flywaySchemaPersistsDefaultVariantAndMovement() {
        var category = persist(new Category("CUFFLINKS", DimensionPolicy.FORBIDDEN, DimensionPolicy.OPTIONAL, null));
        persist(new CategoryTranslation(category, Language.MK, "Манжетни", "manzetni"));
        var product = persist(new Product(category, "CUFF-1", "OLD-01", new BigDecimal("1990")));
        persist(new ProductTranslation(product, Language.MK, "Сребрени манжетни", "srebreni-manzetni", null));
        persist(new ProductTranslation(product, Language.EN, "Silver cufflinks", "silver-cufflinks", null));
        var variant = persist(new ProductVariant(product, "CUFF-1", "OLD-01", "001234", null, null));
        var location = persist(new InventoryLocation("BITOLA", "Bitola"));
        var balance = persist(new InventoryBalance(variant, location));
        var receipt = persist(balance.receive(5, "Opening stock", UUID.randomUUID()));
        entityManager.flush();
        var balanceId = balance.getId();
        var movementId = receipt.getId();
        entityManager.clear();

        var loaded = entityManager.find(InventoryBalance.class, balanceId);
        assertEquals(5, loaded.getAvailable());
        assertNull(loaded.getVariant().getSize());
        assertNull(loaded.getVariant().getColor());
        assertEquals("OLD-01", loaded.getVariant().getOldSku());
        assertEquals(new BigDecimal("1990.00"), loaded.getVariant().getPriceMkd());
        assertEquals(5, entityManager.find(InventoryMovement.class, movementId).getResultingOnHand());
    }

    @Test
    void postgresRejectsDuplicateDimensionlessVariants() {
        var category = persist(new Category("CLIPS", DimensionPolicy.FORBIDDEN, DimensionPolicy.FORBIDDEN, null));
        var product = persist(new Product(category, "CLIP-1", null, new BigDecimal("990")));
        persist(new ProductVariant(product, "CLIP-1-A", null, null, null, null));
        entityManager.flush();
        persist(new ProductVariant(product, "CLIP-1-B", null, null, null, null));
        assertThrows(jakarta.persistence.PersistenceException.class, () -> entityManager.flush());
    }

    @Test
    void postgresAcceptsSharedLegacySkuAcrossDifferentSizeVariants() {
        var category = persist(new Category("SUITS", DimensionPolicy.REQUIRED, DimensionPolicy.REQUIRED, null));
        var color = persist(new ColorOption("NAVY", "Темносина", "Navy", "#112244"));
        var size50 = persist(new SizeOption("EU-SUIT", "50", "50"));
        var size52 = persist(new SizeOption("EU-SUIT", "52", "52"));
        var product = persist(new Product(category, "SUIT-1", "OLD-SUIT", new BigDecimal("12990")));
        persist(new ProductVariant(product, "SUIT-1-50", "OLD-SUIT", null, size50, color));
        persist(new ProductVariant(product, "SUIT-1-52", "OLD-SUIT", null, size52, color));
        entityManager.flush();
        assertEquals(2L, entityManager.createQuery(
                "select count(v) from ProductVariant v where v.oldSku = :oldSku", Long.class)
                .setParameter("oldSku", "OLD-SUIT").getSingleResult());
    }

    private <T> T persist(T entity) {
        entityManager.persist(entity);
        return entity;
    }
}
