package com.davidskyspace.hexarch.shared.repository;

import java.util.List;
import java.util.Optional;

import com.davidskyspace.hexarch.shared.core.Result;

/**
 * Common Port contract every domain's {@code XxxRepositoryPort} extends, equivalent to
 * the NestJS template's {@code shared/interfaces/repository.interface.ts}
 * ({@code IRepository<T>}). Lives in {@code shared} rather than any one domain because
 * it is the shape every domain's persistence boundary shares, not domain-specific
 * behavior itself (spec section 3.1).
 *
 * @param <T> the domain entity type
 */
public interface Repository<T> {

    Result<List<T>> findAll();

    Result<Optional<T>> findOne(Long id);

    Result<T> create(T entity);

    Result<Optional<T>> update(Long id, T entity);

    Result<Boolean> delete(Long id);
}
