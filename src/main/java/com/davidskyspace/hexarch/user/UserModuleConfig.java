package com.davidskyspace.hexarch.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.davidskyspace.hexarch.user.infrastructure.mapper.UserEntityMapper;

/**
 * Stands in for the NestJS template's {@code UserModule.register()}; Spring has no
 * {@code @Module} construct, so this is the only place the User domain's boundary is
 * written down explicitly. It doesn't re-declare {@link UserController} or
 * {@link UserService} as beans (component scanning already does that); it just wires
 * the plain {@link UserEntityMapper} collaborator, the one thing scanning wouldn't
 * otherwise register on its own.
 */
@Configuration
public class UserModuleConfig {

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }
}
