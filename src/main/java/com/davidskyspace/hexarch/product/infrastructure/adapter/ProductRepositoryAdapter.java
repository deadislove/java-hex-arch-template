package com.davidskyspace.hexarch.product.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.product.domain.port.ProductRepositoryPort;
import com.davidskyspace.hexarch.product.infrastructure.entity.ProductJpaEntity;
import com.davidskyspace.hexarch.product.infrastructure.mapper.ProductEntityMapper;
import com.davidskyspace.hexarch.product.infrastructure.repository.ProductJpaRepository;
import com.davidskyspace.hexarch.shared.core.Result;

/**
 * Adapter implementing {@link ProductRepositoryPort} on top of Spring Data JPA,
 * equivalent to the NestJS template's
 * {@code products/infra/typeorm/repositories/product-typeorm.repository.ts}
 * (spec section 3.1, matches the spec's own code sample verbatim).
 */
@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final ProductJpaRepository jpaRepository;
    private final ProductEntityMapper mapper;

    public ProductRepositoryAdapter(ProductJpaRepository jpaRepository, ProductEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Result<ProductEntity> create(ProductEntity entity) {
        try {
            ProductJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(entity));
            return Result.ok(mapper.toDomain(saved));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<ProductEntity>> findAll() {
        try {
            List<ProductEntity> products = jpaRepository.findAll().stream().map(mapper::toDomain).toList();
            return Result.ok(products);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<ProductEntity>> findOne(Long id) {
        try {
            return Result.ok(jpaRepository.findById(id).map(mapper::toDomain));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<ProductEntity>> update(Long id, ProductEntity entity) {
        try {
            Optional<ProductJpaEntity> existing = jpaRepository.findById(id);
            if (existing.isEmpty()) {
                return Result.ok(Optional.empty());
            }
            ProductJpaEntity toSave = existing.get();
            toSave.setName(entity.getName());
            toSave.setDescription(entity.getDescription());
            toSave.setPrice(entity.getPrice());
            toSave.setStock(entity.getStock());
            toSave.setCategory(entity.getCategory());
            toSave.setActive(entity.isActive());
            ProductJpaEntity saved = jpaRepository.save(toSave);
            return Result.ok(Optional.of(mapper.toDomain(saved)));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Boolean> delete(Long id) {
        try {
            if (!jpaRepository.existsById(id)) {
                return Result.ok(false);
            }
            jpaRepository.deleteById(id);
            return Result.ok(true);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}
