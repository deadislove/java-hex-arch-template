package com.davidskyspace.hexarch.user;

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

import com.davidskyspace.hexarch.shared.dto.ApiResponseDto;
import com.davidskyspace.hexarch.user.application.dto.request.CreateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full Spring context + real HTTP round trip over a random port, the template's e2e
 * layer (equivalent to the NestJS version's {@code test/} e2e suite, spec section 6):
 * controller -> {@code UserService} -> {@code UserRepositoryAdapter} -> H2.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class UserControllerE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsAndFetchesUser() {
        CreateUserRequestDto request = new CreateUserRequestDto();
        request.setName("dave");
        request.setEmail("dave@example.com");

        ResponseEntity<ApiResponseDto<UserResponseDto>> createResponse = restTemplate.exchange(
                "/api/users",
                HttpMethod.POST,
                new HttpEntity<>(request),
                new ParameterizedTypeReference<ApiResponseDto<UserResponseDto>>() {
                });

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().success()).isTrue();
        Long id = createResponse.getBody().data().getId();

        ResponseEntity<ApiResponseDto<UserResponseDto>> getResponse = restTemplate.exchange(
                "/api/users/" + id,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponseDto<UserResponseDto>>() {
                });

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().data().getName()).isEqualTo("dave");
    }

    @Test
    void returnsNotFoundForMissingUser() {
        ResponseEntity<ApiResponseDto<UserResponseDto>> response = restTemplate.exchange(
                "/api/users/999999",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponseDto<UserResponseDto>>() {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().success()).isFalse();
    }

    @Test
    void rejectsZeroIdWithBadRequest() {
        ResponseEntity<ApiResponseDto<UserResponseDto>> response = restTemplate.exchange(
                "/api/users/0",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponseDto<UserResponseDto>>() {
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
