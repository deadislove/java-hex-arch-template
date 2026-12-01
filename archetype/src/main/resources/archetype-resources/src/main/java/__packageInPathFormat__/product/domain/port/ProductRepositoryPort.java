package ${package}.product.domain.port;

import ${package}.product.domain.entity.ProductEntity;
import ${package}.shared.repository.Repository;

/**
 * Port the Product domain's {@code application} layer depends on, equivalent to the
 * NestJS template's {@code products/domain/interfaces/product.repository.ts}
 * ({@code IProductRepositoryPort}). Implemented by
 * {@link ${package}.product.infrastructure.adapter.ProductRepositoryAdapter}
 * (spec section 3.1).
 */
public interface ProductRepositoryPort extends Repository<ProductEntity> {
}
