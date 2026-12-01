package com.davidskyspace.hexarch.product.infrastructure.mapper;

import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.product.infrastructure.entity.ProductJpaEntity;

/**
 * Hand-written domain &lt;-&gt; JPA entity mapper (spec section 5 lists MapStruct as an
 * alternative; a hand-written mapper keeps this template dependency-light).
 */
public class ProductEntityMapper {

    public ProductEntity toDomain(ProductJpaEntity jpaEntity) {
        if (jpaEntity == null) {
            return null;
        }
        return new ProductEntity(jpaEntity.getId(), jpaEntity.getName(), jpaEntity.getDescription(),
                jpaEntity.getPrice(), jpaEntity.getStock(), jpaEntity.getCategory(), jpaEntity.isActive(),
                jpaEntity.getCreatedAt(), jpaEntity.getUpdatedAt());
    }

    public ProductJpaEntity toJpaEntity(ProductEntity domain) {
        if (domain == null) {
            return null;
        }
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setPrice(domain.getPrice());
        entity.setStock(domain.getStock());
        entity.setCategory(domain.getCategory());
        entity.setActive(domain.isActive());
        return entity;
    }
}
