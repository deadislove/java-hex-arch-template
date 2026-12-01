package ${package}.product.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ${package}.product.infrastructure.entity.ProductJpaEntity;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. Not the Port —
 * see {@link ${package}.product.domain.port.ProductRepositoryPort} for
 * that;
 * {@link ${package}.product.infrastructure.adapter.ProductRepositoryAdapter}
 * is the Adapter that bridges the two.
 */
public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Long> {
}
