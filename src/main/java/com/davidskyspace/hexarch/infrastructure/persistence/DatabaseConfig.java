package com.davidskyspace.hexarch.infrastructure.persistence;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Global, non-domain-specific database wiring, equivalent to the NestJS template's
 * {@code infra/typeorm/database/database.module.ts}. The connection itself is picked
 * by {@link com.davidskyspace.hexarch.config.datasource.DataSourceFactory}; this class
 * only makes explicit what Spring Boot's component scan already does implicitly for an
 * app rooted at {@code com.davidskyspace.hexarch}: every {@code @Entity} and
 * {@code JpaRepository} under any domain's {@code infrastructure} package is picked up
 * automatically, with no central entity registration file (spec section 3.5). This
 * mirrors the NestJS template's dynamic TypeORM entity loading.
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.davidskyspace.hexarch")
@EntityScan(basePackages = "com.davidskyspace.hexarch")
public class DatabaseConfig {
}
