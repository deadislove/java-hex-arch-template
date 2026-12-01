package com.davidskyspace.hexarch.user.infrastructure.adapter;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.user.domain.entity.UserEntity;
import com.davidskyspace.hexarch.user.infrastructure.mapper.UserEntityMapper;
import com.davidskyspace.hexarch.user.infrastructure.repository.UserJpaRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@code @DataJpaTest} boots only the JPA slice against embedded H2: no web layer, no
 * full {@code ApplicationContext}. This is the persistence-layer test tier (spec
 * section 6).
 */
@DataJpaTest
class UserRepositoryAdapterTest {

    @Autowired
    private UserJpaRepository userJpaRepository;

    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UserRepositoryAdapter(userJpaRepository, new UserEntityMapper());
    }

    @Test
    void createsAndFindsUser() {
        UserEntity saved = adapter.create(new UserEntity(null, "bob", "bob@example.com")).getValue();

        Result<Optional<UserEntity>> found = adapter.findOne(saved.getId());

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isPresent();
        assertThat(found.getValue().get().getName()).isEqualTo("bob");
    }

    @Test
    void findsUserByEmail() {
        adapter.create(new UserEntity(null, "erin", "erin@example.com"));

        Result<Optional<UserEntity>> found = adapter.findByEmail("erin@example.com");

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isPresent();
        assertThat(found.getValue().get().getName()).isEqualTo("erin");
    }

    @Test
    void returnsEmptyOptionalWhenUserMissing() {
        Result<Optional<UserEntity>> found = adapter.findOne(999L);

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isEmpty();
    }

    @Test
    void deletesUser() {
        UserEntity saved = adapter.create(new UserEntity(null, "carol", "carol@example.com")).getValue();

        Result<Boolean> deleted = adapter.delete(saved.getId());

        assertThat(deleted.getValue()).isTrue();
        assertThat(adapter.findOne(saved.getId()).getValue()).isEmpty();
    }
}
