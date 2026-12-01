package com.davidskyspace.hexarch.product;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.davidskyspace.hexarch.product.application.dto.request.CreateProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.request.UserWithProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.response.ProductResponseDto;
import com.davidskyspace.hexarch.product.application.dto.response.UserWithProductResponseDto;
import com.davidskyspace.hexarch.shared.dto.ApiResponseDto;
import com.davidskyspace.hexarch.user.application.dto.request.CreateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full Spring context + real HTTP round trip (spec section 6), including the
 * cross-domain {@code /api/products/user-with-product/{userId}} endpoint from spec
 * section 3.2: controller -> {@code ProductService} -> (injected) {@code UserService}
 * + {@code ProductRepositoryAdapter} -> H2, exercised end to end.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ProductControllerE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsAndFetchesProduct() {
        CreateProductRequestDto request = new CreateProductRequestDto();
        request.setName("Gadget");
        request.setDescription("A gadget");
        request.setPrice(new BigDecimal("19.99"));

        ResponseEntity<ApiResponseDto<ProductResponseDto>> createResponse = restTemplate.exchange(
                "/api/products",
                HttpMethod.POST,
                new HttpEntity<>(request),
                new ParameterizedTypeReference<ApiResponseDto<ProductResponseDto>>() {
                });

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = createResponse.getBody().data().getId();

        ResponseEntity<ApiResponseDto<ProductResponseDto>> getResponse = restTemplate.exchange(
                "/api/products/" + id,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponseDto<ProductResponseDto>>() {
                });

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().data().getName()).isEqualTo("Gadget");
    }

    @Test
    void userWithProductEndpointCombinesBothDomainsEndToEnd() {
        CreateUserRequestDto userRequest = new CreateUserRequestDto();
        userRequest.setName("frank");
        userRequest.setEmail("frank@example.com");
        ResponseEntity<ApiResponseDto<UserResponseDto>> userResponse = restTemplate.exchange(
                "/api/users",
                HttpMethod.POST,
                new HttpEntity<>(userRequest),
                new ParameterizedTypeReference<ApiResponseDto<UserResponseDto>>() {
                });
        Long userId = userResponse.getBody().data().getId();

        CreateProductRequestDto productRequest = new CreateProductRequestDto();
        productRequest.setName("Widget");
        productRequest.setPrice(new BigDecimal("4.50"));
        restTemplate.exchange(
                "/api/products",
                HttpMethod.POST,
                new HttpEntity<>(productRequest),
                new ParameterizedTypeReference<ApiResponseDto<ProductResponseDto>>() {
                });

        ResponseEntity<ApiResponseDto<UserWithProductResponseDto>> response = restTemplate.exchange(
                "/api/products/user-with-product/" + userId,
                HttpMethod.POST,
                new HttpEntity<>(new UserWithProductRequestDto(userId)),
                new ParameterizedTypeReference<ApiResponseDto<UserWithProductResponseDto>>() {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data().getUser()).isNotNull();
        assertThat(response.getBody().data().getProducts()).isNotNull();
    }
}
