package com.davidskyspace.hexarch.product;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.davidskyspace.hexarch.product.infrastructure.mapper.ProductEntityMapper;
import com.davidskyspace.hexarch.user.UserModuleConfig;

/**
 * Product's counterpart to {@code UserModuleConfig}. The
 * {@code @Import(UserModuleConfig.class)} below is the one line that documents the
 * cross-domain dependency: Product calls User's service directly (spec section 3.2),
 * never the reverse. Otherwise this just wires the plain {@link ProductEntityMapper}
 * collaborator, same reasoning as {@code UserModuleConfig}.
 */
@Configuration
@Import(UserModuleConfig.class)
public class ProductModuleConfig {

    @Bean
    public ProductEntityMapper productEntityMapper() {
        return new ProductEntityMapper();
    }
}
