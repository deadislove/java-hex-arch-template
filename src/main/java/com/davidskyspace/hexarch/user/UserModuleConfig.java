package com.davidskyspace.hexarch.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.davidskyspace.hexarch.user.infrastructure.mapper.UserEntityMapper;

/**
 * Explicit boundary marker for the User domain, standing in for the NestJS template's
 * {@code UserModule.register()} ({@code providers} / {@code exports}). Spring has no
 * {@code @Module} mechanism — {@link UserController}, {@link UserService} and
 * {@link com.davidskyspace.hexarch.user.infrastructure.adapter.UserRepositoryAdapter}
 * are already picked up by component scanning via their own {@code @RestController} /
 * {@code @Service} / {@code @Component} annotations (spec section 2's code sample
 * annotates them directly), so this class doesn't re-declare those beans — doing so
 * would create duplicate bean definitions.
 *
 * <p>What this class *does* own explicitly, mirroring a NestJS module's
 * {@code providers} list for a plain (non-{@code @Injectable}) collaborator: the
 * hand-written {@link UserEntityMapper}, which
 * {@link com.davidskyspace.hexarch.user.infrastructure.adapter.UserRepositoryAdapter}
 * depends on. {@code UserService} is the one bean of this domain other domains are
 * meant to depend on directly (see {@code ProductModuleConfig}'s {@code @Import}),
 * which is this class's equivalent of a NestJS module's {@code exports: [UserService]}.
 */
@Configuration
public class UserModuleConfig {

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }
}
