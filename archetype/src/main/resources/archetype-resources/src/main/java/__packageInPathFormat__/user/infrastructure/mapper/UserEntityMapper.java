package ${package}.user.infrastructure.mapper;

import ${package}.user.domain.entity.UserEntity;
import ${package}.user.infrastructure.entity.UserJpaEntity;

/**
 * Hand-written domain &lt;-&gt; JPA entity mapper (spec section 5 lists MapStruct as an
 * alternative; a hand-written mapper keeps this template dependency-light). Equivalent
 * to the NestJS template's {@code plainToInstance(UserEntity, ...)} calls scattered
 * through {@code UserTypeOrmRepository}, centralized here instead.
 */
public class UserEntityMapper {

    public UserEntity toDomain(UserJpaEntity jpaEntity) {
        if (jpaEntity == null) {
            return null;
        }
        return new UserEntity(jpaEntity.getId(), jpaEntity.getName(), jpaEntity.getEmail());
    }

    public UserJpaEntity toJpaEntity(UserEntity domain) {
        if (domain == null) {
            return null;
        }
        return new UserJpaEntity(domain.getId(), domain.getName(), domain.getEmail());
    }
}
