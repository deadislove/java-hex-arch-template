package com.davidskyspace.hexarch.product.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.davidskyspace.hexarch.product.infrastructure.entity.ProductJpaEntity;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. This is not the
 * Port; see {@link com.davidskyspace.hexarch.product.domain.port.ProductRepositoryPort}
 * for that.
 * {@link com.davidskyspace.hexarch.product.infrastructure.adapter.ProductRepositoryAdapter}
 * is the Adapter bridging the two.
 */
public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Long> {
}
