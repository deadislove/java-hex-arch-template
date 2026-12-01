package ${package}.user.domain.port;

import java.util.Optional;

import ${package}.shared.core.Result;
import ${package}.shared.repository.Repository;
import ${package}.user.domain.entity.UserEntity;

/**
 * Port the User domain's {@code application} layer depends on, equivalent to the
 * NestJS template's {@code users/domain/interfaces/user.repository.ts}
 * ({@code IUserRepositoryPort}). Implemented by
 * {@link ${package}.user.infrastructure.adapter.UserRepositoryAdapter}
 * (spec section 3.1).
 */
public interface UserRepositoryPort extends Repository<UserEntity> {

    Result<Optional<UserEntity>> findByEmail(String email);
}
