package com.davidskyspace.hexarch.product.domain.port;

import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.shared.repository.Repository;

/**
 * Port the Product domain's {@code application} layer depends on, equivalent to the
 * NestJS template's {@code products/domain/interfaces/product.repository.ts}
 * ({@code IProductRepositoryPort}). Implemented by
 * {@link com.davidskyspace.hexarch.product.infrastructure.adapter.ProductRepositoryAdapter}
 * (spec section 3.1).
 */
public interface ProductRepositoryPort extends Repository<ProductEntity> {
}
