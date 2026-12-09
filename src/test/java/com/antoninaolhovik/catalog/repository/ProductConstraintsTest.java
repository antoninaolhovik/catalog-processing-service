package com.antoninaolhovik.catalog.repository;

import com.antoninaolhovik.catalog.TestcontainersConfiguration;
import com.antoninaolhovik.catalog.model.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.antoninaolhovik.catalog.repository.TestEntities.createTestProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductConstraintsTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldRejectSameSkuForSamePartner() {
        productRepository.saveAndFlush(createTestProduct("802999", "PARTNER-A"));

        assertThatThrownBy(() -> productRepository.saveAndFlush(createTestProduct("802999", "PARTNER-A")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_products_partner_sku");
    }

    @Test
    void shouldAllowSameSkuForDifferentPartners() {
        productRepository.saveAndFlush(createTestProduct("802999", "PARTNER-A"));
        productRepository.saveAndFlush(createTestProduct("802999", "PARTNER-B"));

        assertThat(productRepository.count()).isEqualTo(2);
    }

    @Test
    void shouldRejectZeroPrice() {
        Product product = createTestProduct("802999", "PARTNER-A");
        product.setPrice(BigDecimal.ZERO);

        assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_products_price_positive");
    }

    @Test
    void shouldRejectSpecialPriceNotBelowPrice() {
        Product product = createTestProduct("802999", "PARTNER-A");
        product.setSpecialPrice(product.getPrice());

        assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_products_special_price");
    }

    @Test
    void shouldRejectSpecialPriceWithoutDates() {
        Product product = createTestProduct("802999", "PARTNER-A");
        product.setSpecialFrom(null);
        product.setSpecialTo(null);

        assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_products_special_dates");
    }

    @Test
    void shouldRejectSpecialFromAfterSpecialTo() {
        Product product = createTestProduct("802999", "PARTNER-A");
        product.setSpecialFrom(LocalDate.parse("2026-04-01"));
        product.setSpecialTo(LocalDate.parse("2026-03-01"));

        assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_products_special_dates");
    }
}
