package com.davidskyspace.hexarch.user.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.user.domain.entity.UserEntity;
import com.davidskyspace.hexarch.user.domain.port.UserRepositoryPort;
import com.davidskyspace.hexarch.user.infrastructure.entity.UserJpaEntity;
import com.davidskyspace.hexarch.user.infrastructure.mapper.UserEntityMapper;
import com.davidskyspace.hexarch.user.infrastructure.repository.UserJpaRepository;

/**
 * Adapter implementing {@link UserRepositoryPort} on top of Spring Data JPA, equivalent
 * to the NestJS template's {@code users/infra/typeorm/repositories/user-typeorm.repository.ts}
 * ({@code UserTypeOrmRepository}). Spring injects this by type wherever
 * {@code UserRepositoryPort} is requested (spec section 3.1); no DI token string is
 * needed, unlike the NestJS version's {@code @Inject('IUserRepositoryPort')}.
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository, UserEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Result<List<UserEntity>> findAll() {
        try {
            List<UserEntity> users = jpaRepository.findAll().stream().map(mapper::toDomain).toList();
            return Result.ok(users);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<UserEntity>> findOne(Long id) {
        try {
            return Result.ok(jpaRepository.findById(id).map(mapper::toDomain));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<UserEntity> create(UserEntity entity) {
        try {
            UserJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(entity));
            return Result.ok(mapper.toDomain(saved));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<UserEntity>> update(Long id, UserEntity entity) {
        try {
            Optional<UserJpaEntity> existing = jpaRepository.findById(id);
            if (existing.isEmpty()) {
                return Result.ok(Optional.empty());
            }
            UserJpaEntity toSave = existing.get();
            toSave.setName(entity.getName());
            toSave.setEmail(entity.getEmail());
            UserJpaEntity saved = jpaRepository.save(toSave);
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

    @Override
    public Result<Optional<UserEntity>> findByEmail(String email) {
        try {
            return Result.ok(jpaRepository.findByEmail(email).map(mapper::toDomain));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}
