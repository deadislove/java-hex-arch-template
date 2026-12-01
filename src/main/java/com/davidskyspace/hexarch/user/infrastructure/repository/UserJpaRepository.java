package com.davidskyspace.hexarch.user.infrastructure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.davidskyspace.hexarch.user.infrastructure.entity.UserJpaEntity;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. Equivalent to the
 * NestJS template's TypeORM {@code Repository<UserTypeOrmEntity>} injected into
 * {@code UserTypeOrmRepository}. This is not the Port; see
 * {@link com.davidskyspace.hexarch.user.domain.port.UserRepositoryPort} for that.
 * {@link com.davidskyspace.hexarch.user.infrastructure.adapter.UserRepositoryAdapter}
 * is the Adapter bridging the two.
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    Optional<UserJpaEntity> findByEmail(String email);
}
