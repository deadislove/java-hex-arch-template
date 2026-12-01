package com.davidskyspace.hexarch.product.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.davidskyspace.hexarch.product.infrastructure.entity.ProductJpaEntity;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. Not the Port —
 * see {@link com.davidskyspace.hexarch.product.domain.port.ProductRepositoryPort} for
 * that;
 * {@link com.davidskyspace.hexarch.product.infrastructure.adapter.ProductRepositoryAdapter}
 * is the Adapter that bridges the two.
 */
public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Long> {
}
