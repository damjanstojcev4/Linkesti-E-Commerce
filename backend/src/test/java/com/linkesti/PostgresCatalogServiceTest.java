package com.linkesti;

import com.linkesti.catalog.service.*;
import com.linkesti.inventory.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

import static com.linkesti.catalog.model.DimensionPolicy.*;
import static com.linkesti.catalog.model.Language.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PostgresCatalogServiceTest extends PostgresTestSupport {
    @Autowired CategoryService categories;
    @Autowired ProductService products;
    @Autowired AttributeService attributes;
    @Autowired VariantService variants;
    @Autowired LegacySkuService legacy;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;

    private UUID accessory() {
        return categories.create("acc", FORBIDDEN, OPTIONAL, null, Map.of()).id();
    }

    private UUID product() {
        return products.create(accessory(), "pin", "001", BigDecimal.TEN, Map.of()).id();
    }

    @Test
    void hierarchyAndLocalizedUpdates() {
        var root = accessory();
        var child = categories.create("pins", FORBIDDEN, OPTIONAL, null,
                Map.of(EN, new CategoryService.Text("Pins", "pins")));
        categories.changeParent(child.id(), root);
        categories.putTranslation(child.id(), MK, new CategoryService.Text("Игли", "pins"));
        categories.putTranslation(child.id(), EN, new CategoryService.Text("Lapel pins", "pins"));
        em.clear();
        assertThat(categories.byCode("pins").parentId()).isEqualTo(root);
        assertThat(categories.translation(child.id(), MK).orElseThrow().name()).isEqualTo("Игли");
        assertThat(categories.translation(child.id(), EN).orElseThrow().name()).isEqualTo("Lapel pins");
        assertThat(categories.list(1, 1).getContent()).containsExactly(categories.get(child.id()));
        assertThatIllegalArgumentException().isThrownBy(() -> categories.changeParent(root, child.id()));
    }

    @Test
    void pricedVariantAndTranslations() {
        var category = categories.create("shirt", REQUIRED, REQUIRED, null, Map.of());
        var size = attributes.createSize("EU", "50", "50");
        var color = attributes.createColor("red", "Црвена", null, null);
        attributes.relabelSize(size.id(), "EU 50");
        attributes.updateColor(color.id(), "Црвена", "Red", "#ff0000");
        var item = products.create(category.id(), "a", null, BigDecimal.ONE,
                Map.of(MK, new ProductService.Text("Кошула", "shirt", null)));
        products.putTranslation(item.id(), EN, new ProductService.Text("Shirt", "shirt", "Cotton"));
        products.putTranslation(item.id(), MK, new ProductService.Text("Кошула", "shirt", "Памук"));
        var variant = variants.create(item.id(), "a-50", null, size.id(), color.id());
        products.changePrice(item.id(), new BigDecimal("49.95"));
        em.clear();
        assertThat(attributes.size(size.id()).label()).isEqualTo("EU 50");
        assertThat(attributes.color(color.id()).hexCode()).isEqualTo("#FF0000");
        assertThat(products.translation(item.id(), MK).orElseThrow().description()).isEqualTo("Памук");
        assertThat(products.translation(item.id(), EN).orElseThrow().name()).isEqualTo("Shirt");
        assertThat(products.byModelCode("a").priceMkd()).isEqualByComparingTo("49.95");
        assertThat(variants.bySku("a-50").priceMkd()).isEqualByComparingTo("49.95");
        assertThat(variants.forProduct(item.id(), 0, 1).getContent()).containsExactly(variants.get(variant.id()));
    }

    @Test
    void sharedIdentifiersRemainAmbiguousAcrossPages() {
        var id = product();
        var variant = variants.create(id, "p", null, null, null);
        var other = products.create(products.get(id).categoryId(), "tie", null, BigDecimal.ONE, Map.of());
        legacy.assignVariant(variant.id(), "001");
        legacy.assignProduct(other.id(), "001");
        em.clear();
        var page = legacy.lookup("001", 1, 1);
        assertThat(page.ambiguous()).isTrue();
        assertThat(page.products().getContent()).containsExactly(products.get(other.id()));
        assertThat(page.variants().getTotalElements()).isOne();
        assertThat(legacy.lookup("1", 0, 1).products()).isEmpty();
        assertThat(products.list(0, 1).getTotalElements()).isEqualTo(2);
    }

    @Test
    void inventoryAndMappingsSurviveUpdates() {
        var id = product();
        var variant = variants.create(id, "p", "0002", null, null);
        var location = new InventoryLocation("shop", "Shop");
        em.persist(location);
        var balance = new InventoryBalance(em.find(com.linkesti.catalog.model.ProductVariant.class, variant.id()), location);
        em.persist(balance);
        em.persist(balance.receive(8, "Receipt", UUID.randomUUID()));
        em.flush();
        em.clear();
        var stock = jdbc.queryForList("select * from inventory_balances");
        var history = jdbc.queryForList("select * from inventory_movements");
        products.changePrice(id, BigDecimal.ZERO);
        variants.archive(variant.id());
        em.clear();
        assertThat(variants.bySku("p").active()).isFalse();
        assertThat(variants.get(variant.id()).oldSku()).isEqualTo("0002");
        assertThat(products.get(id).oldSku()).isEqualTo("001");
        assertThat(jdbc.queryForList("select * from inventory_balances")).isEqualTo(stock);
        assertThat(jdbc.queryForList("select * from inventory_movements")).isEqualTo(history);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void failedVariantRollsBackFlushedProductAndTranslations(
            @Autowired org.springframework.transaction.support.TransactionTemplate transaction) {
        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            var id = products.create(accessory(), "pin", null, BigDecimal.ONE,
                    Map.of(EN, new ProductService.Text("Pin", "pin", null))).id();
            variants.create(id, "pin-a", null, null, null);
            variants.create(id, "pin-b", null, null, null);
        })).isInstanceOf(DataIntegrityViolationException.class);
        for (String table : List.of("categories", "products", "product_translations", "product_variants")) {
            assertThat(jdbc.queryForObject("select count(*) from " + table, Long.class)).isZero();
        }
    }

    @Test
    void duplicateModel() {
        var id = product();
        assertThatThrownBy(() -> products.create(products.get(id).categoryId(), "PIN", null, BigDecimal.ONE, Map.of()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void duplicateSku() {
        var id = product();
        variants.create(id, "x", null, null, null);
        var color = attributes.createColor("a", "A", null, null);
        assertThatThrownBy(() -> variants.create(id, "X", null, null, color.id()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void duplicateCategory() {
        accessory();
        assertThatThrownBy(() -> accessory())
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void duplicateSize() {
        attributes.createSize("EU", "L", "Large");
        assertThatThrownBy(() -> attributes.createSize("eu", "l", "L"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void duplicateColor() {
        attributes.createColor("a", "A", null, null);
        assertThatThrownBy(() -> attributes.createColor("A", "A", null, null))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void missingCategory() {
        assertThatThrownBy(() -> products.create(UUID.randomUUID(), "a", null, BigDecimal.ONE, Map.of()))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void missingSize() {
        var id = product();
        assertThatThrownBy(() -> variants.create(id, "x", null, UUID.randomUUID(), null))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void missingColor() {
        var id = product();
        assertThatThrownBy(() -> variants.create(id, "x", null, null, UUID.randomUUID()))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void forbiddenSize() {
        var id = product();
        var size = attributes.createSize("EU", "L", "L");
        assertThatThrownBy(() -> variants.create(id, "x", null, size.id(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requiredSize() {
        var category = categories.create("suit", REQUIRED, OPTIONAL, null, Map.of());
        var id = products.create(category.id(), "s", null, BigDecimal.ONE, Map.of()).id();
        assertThatThrownBy(() -> variants.create(id, "x", null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
