package com.davidskyspace.hexarch.user.domain.port;

import java.util.Optional;

import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.shared.repository.Repository;
import com.davidskyspace.hexarch.user.domain.entity.UserEntity;

/**
 * Port the User domain's {@code application} layer depends on, equivalent to the
 * NestJS template's {@code users/domain/interfaces/user.repository.ts}
 * ({@code IUserRepositoryPort}). Implemented by
 * {@link com.davidskyspace.hexarch.user.infrastructure.adapter.UserRepositoryAdapter}
 * (spec section 3.1).
 */
public interface UserRepositoryPort extends Repository<UserEntity> {

    Result<Optional<UserEntity>> findByEmail(String email);
}
