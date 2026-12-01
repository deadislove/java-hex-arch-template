package com.davidskyspace.hexarch.user.application;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.shared.exception.BusinessException;
import com.davidskyspace.hexarch.user.application.dto.request.CreateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;
import com.davidskyspace.hexarch.user.domain.entity.UserEntity;
import com.davidskyspace.hexarch.user.domain.port.UserRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pure JUnit 5 + Mockito test: no Spring context, proving {@code UserService} only
 * depends on the {@link UserRepositoryPort} contract (spec section 6).
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Test
    void createsUserAndReturnsResponseDto() {
        UserService userService = new UserService(userRepositoryPort);
        UserEntity saved = new UserEntity(1L, "alice", "alice@example.com");
        when(userRepositoryPort.create(any(UserEntity.class))).thenReturn(Result.ok(saved));

        CreateUserRequestDto dto = new CreateUserRequestDto();
        dto.setName("alice");
        dto.setEmail("alice@example.com");

        UserResponseDto response = userService.createUser(dto);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("alice");
    }

    @Test
    void propagatesRepositoryFailureAsBusinessException() {
        UserService userService = new UserService(userRepositoryPort);
        when(userRepositoryPort.create(any(UserEntity.class))).thenReturn(Result.fail("email already in use"));

        CreateUserRequestDto dto = new CreateUserRequestDto();
        dto.setName("alice");
        dto.setEmail("alice@example.com");

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("email already in use");
    }

    @Test
    void findAllWithZeroIdReturnsEveryUser() {
        UserService userService = new UserService(userRepositoryPort);
        UserEntity entity = new UserEntity(1L, "bob", "bob@example.com");
        when(userRepositoryPort.findAll()).thenReturn(Result.ok(List.of(entity)));

        Object result = userService.findAll(0L);

        assertThat(result).isInstanceOf(List.class);
        assertThat((List<?>) result).hasSize(1);
    }

    @Test
    void findAllWithNonZeroIdReturnsSingleUser() {
        UserService userService = new UserService(userRepositoryPort);
        UserEntity entity = new UserEntity(2L, "carol", "carol@example.com");
        when(userRepositoryPort.findOne(2L)).thenReturn(Result.ok(Optional.of(entity)));

        Object result = userService.findAll(2L);

        assertThat(result).isInstanceOf(UserResponseDto.class);
        assertThat(((UserResponseDto) result).getName()).isEqualTo("carol");
    }

    @Test
    void getUserThrowsNotFoundWhenMissing() {
        UserService userService = new UserService(userRepositoryPort);
        when(userRepositoryPort.findOne(99L)).thenReturn(Result.ok(Optional.empty()));

        assertThatThrownBy(() -> userService.getUser(99L)).isInstanceOf(BusinessException.class);
    }
}
