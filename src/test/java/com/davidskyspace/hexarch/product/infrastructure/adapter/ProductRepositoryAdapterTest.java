package com.davidskyspace.hexarch.product.infrastructure.adapter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.product.infrastructure.mapper.ProductEntityMapper;
import com.davidskyspace.hexarch.product.infrastructure.repository.ProductJpaRepository;
import com.davidskyspace.hexarch.shared.core.Result;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@code @DataJpaTest} boots only the JPA slice against embedded H2. This is the
 * persistence-layer test tier (spec section 6).
 */
@DataJpaTest
class ProductRepositoryAdapterTest {

    @Autowired
    private ProductJpaRepository productJpaRepository;

    private ProductRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ProductRepositoryAdapter(productJpaRepository, new ProductEntityMapper());
    }

    @Test
    void createsAndFindsProduct() {
        ProductEntity saved = adapter.create(new ProductEntity(null, "Gadget", "A gadget",
                new BigDecimal("19.99"), 5, "electronics", true, Instant.now(), Instant.now())).getValue();

        Result<Optional<ProductEntity>> found = adapter.findOne(saved.getId());

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isPresent();
        assertThat(found.getValue().get().getName()).isEqualTo("Gadget");
    }

    @Test
    void updatesProduct() {
        ProductEntity saved = adapter.create(new ProductEntity(null, "Gizmo", "A gizmo",
                new BigDecimal("5.00"), 1, "tools", true, Instant.now(), Instant.now())).getValue();

        ProductEntity update = new ProductEntity(saved.getId(), "Gizmo v2", "An updated gizmo",
                new BigDecimal("7.50"), 2, "tools", false, null, null);
        Result<Optional<ProductEntity>> updated = adapter.update(saved.getId(), update);

        assertThat(updated.isSuccess()).isTrue();
        assertThat(updated.getValue()).isPresent();
        assertThat(updated.getValue().get().getName()).isEqualTo("Gizmo v2");
        assertThat(updated.getValue().get().getPrice()).isEqualByComparingTo("7.50");
    }

    @Test
    void deletesProduct() {
        ProductEntity saved = adapter.create(new ProductEntity(null, "Thingamajig", null,
                new BigDecimal("1.00"), 0, null, true, Instant.now(), Instant.now())).getValue();

        Result<Boolean> deleted = adapter.delete(saved.getId());

        assertThat(deleted.getValue()).isTrue();
        assertThat(adapter.findOne(saved.getId()).getValue()).isEmpty();
    }
}
