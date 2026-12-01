package com.davidskyspace.hexarch.product.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.hexarch.product.application.dto.request.UserWithProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.response.ProductResponseDto;
import com.davidskyspace.hexarch.product.application.dto.response.UserWithProductResponseDto;
import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.product.domain.port.ProductRepositoryPort;
import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.shared.logger.LoggerService;
import com.davidskyspace.hexarch.user.application.UserService;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Pure JUnit 5 + Mockito test: no Spring context. {@code UserService} is mocked here
 * exactly like {@code ProductRepositoryPort}, proving {@code ProductService}'s
 * cross-domain dependency (spec section 3.2) is just another constructor-injected
 * collaborator, not something requiring its own test infrastructure.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @Mock
    private UserService userService;

    private final LoggerService logger = new LoggerService();

    @Test
    void findAllWithZeroIdReturnsEveryProduct() {
        ProductService productService = new ProductService(logger, productRepositoryPort, userService);
        ProductEntity entity = new ProductEntity(1L, "Widget", "A widget", BigDecimal.valueOf(9.99), 10, "tools",
                true, Instant.now(), Instant.now());
        when(productRepositoryPort.findAll()).thenReturn(Result.ok(List.of(entity)));

        Object result = productService.findAll(0L);

        assertThat(result).isInstanceOf(List.class);
        assertThat((List<?>) result).hasSize(1);
    }

    @Test
    void userWithProductCombinesUserAndProductData() {
        ProductService productService = new ProductService(logger, productRepositoryPort, userService);

        UserResponseDto userResponseDto = new UserResponseDto(1L, "alice", "alice@example.com");
        when(userService.findAll(1L)).thenReturn(userResponseDto);

        ProductEntity productEntity = new ProductEntity(1L, "Widget", "A widget", BigDecimal.valueOf(9.99), 10,
                "tools", true, Instant.now(), Instant.now());
        when(productRepositoryPort.findAll()).thenReturn(Result.ok(List.of(productEntity)));

        UserWithProductResponseDto response = productService.userWithProduct(new UserWithProductRequestDto(1L));

        assertThat(response.getUser()).isEqualTo(userResponseDto);
        assertThat(response.getProducts()).isInstanceOf(List.class);
        assertThat((List<?>) response.getProducts()).hasSize(1);
        assertThat(((List<ProductResponseDto>) response.getProducts()).get(0).getName()).isEqualTo("Widget");
    }
}
