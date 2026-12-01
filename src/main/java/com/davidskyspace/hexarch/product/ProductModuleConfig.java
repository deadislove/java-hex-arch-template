package com.davidskyspace.hexarch.product;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.davidskyspace.hexarch.product.infrastructure.mapper.ProductEntityMapper;
import com.davidskyspace.hexarch.user.UserModuleConfig;

/**
 * Explicit boundary marker for the Product domain, standing in for the NestJS
 * template's {@code ProductModule.register()}. The {@code @Import(UserModuleConfig.class)}
 * below documents the same cross-domain dependency the NestJS version declares via
 * {@code imports: [UserModule.register()]} in {@code product.module.ts}: Product
 * depends on User (through {@code ProductService} injecting {@code UserService}, see
 * spec section 3.2), never the other way around.
 *
 * <p>As with {@code UserModuleConfig}, {@link com.davidskyspace.hexarch.product.ProductController},
 * {@link com.davidskyspace.hexarch.product.application.ProductService} and
 * {@link com.davidskyspace.hexarch.product.infrastructure.adapter.ProductRepositoryAdapter}
 * are already registered via their own {@code @RestController} / {@code @Service} /
 * {@code @Component} annotations, so this class only declares the plain
 * {@link ProductEntityMapper} collaborator explicitly.
 */
@Configuration
@Import(UserModuleConfig.class)
public class ProductModuleConfig {

    @Bean
    public ProductEntityMapper productEntityMapper() {
        return new ProductEntityMapper();
    }
}
