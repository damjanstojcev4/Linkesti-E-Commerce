package com.linkesti;

import com.linkesti.catalog.model.*;
import com.linkesti.catalog.repository.*;
import com.linkesti.catalog.service.ProductService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogServiceTest {
    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "0.001", "1000000000000"})
    void rejectsInvalidPricesBeforeWriting(String price) {
        var categories = mock(CategoryRepository.class);
        var products = mock(ProductRepository.class);
        var translations = mock(ProductTranslationRepository.class);
        var service = new ProductService(products, translations, categories);
        var id = UUID.randomUUID();
        when(categories.findById(id)).thenReturn(Optional.of(
                new Category("tie", DimensionPolicy.OPTIONAL, DimensionPolicy.OPTIONAL, null)));
        assertThatIllegalArgumentException().isThrownBy(() ->
                service.create(id, "tie", null, new BigDecimal(price), Map.of()));
        verifyNoInteractions(products, translations);
    }
}
