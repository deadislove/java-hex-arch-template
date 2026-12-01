package com.davidskyspace.hexarch.user.application;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.shared.core.ResultHelper;
import com.davidskyspace.hexarch.shared.exception.BusinessException;
import com.davidskyspace.hexarch.user.application.dto.request.CreateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.request.FindUserByEmailRequestDto;
import com.davidskyspace.hexarch.user.application.dto.request.UpdateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;
import com.davidskyspace.hexarch.user.domain.entity.UserEntity;
import com.davidskyspace.hexarch.user.domain.port.UserRepositoryPort;

/**
 * Application service for the User domain. One {@code @Service} carries every
 * operation here, rather than a use-case class per operation (spec section 3.2).
 */
@Service
public class UserService {

    private final UserRepositoryPort userRepo;

    public UserService(UserRepositoryPort userRepo) {
        this.userRepo = userRepo;
    }

    public UserResponseDto createUser(CreateUserRequestDto dto) {
        UserEntity entity = new UserEntity(null, dto.getName(), dto.getEmail());
        Result<UserEntity> saved = userRepo.create(entity);
        return ResultHelper.handle(saved, UserResponseDto::fromDomain);
    }

    public List<UserResponseDto> getAllUsers() {
        Result<List<UserEntity>> result = userRepo.findAll();
        return ResultHelper.handle(result, entities -> entities.stream().map(UserResponseDto::fromDomain).toList());
    }

    public UserResponseDto getUser(Long id) {
        Result<Optional<UserEntity>> result = userRepo.findOne(id);
        return ResultHelper.handle(result, opt -> opt.map(UserResponseDto::fromDomain)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found: " + id)));
    }

    /**
     * {@code id == 0} (or {@code null}) returns every user; any other id returns one.
     * The NestJS template types this return as a {@code UserResponseModel |
     * UserResponseModel[]} union, which Java has no equivalent for, so it's kept here
     * as {@code Object} rather than forcing an artificial shape onto
     * {@code ProductService.userWithProduct}'s cross-domain call (spec section 3.2).
     */
    public Object findAll(Long id) {
        if (id == null || id == 0L) {
            return getAllUsers();
        }
        return getUser(id);
    }

    public UserResponseDto updateUser(UpdateUserRequestDto dto) {
        UserEntity entity = new UserEntity(dto.getId(), dto.getName(), dto.getEmail());
        Result<Optional<UserEntity>> result = userRepo.update(dto.getId(), entity);
        return ResultHelper.handle(result, opt -> opt.map(UserResponseDto::fromDomain)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found: " + dto.getId())),
                HttpStatus.CONFLICT);
    }

    public boolean deleteUser(Long id) {
        Result<Boolean> result = userRepo.delete(id);
        return ResultHelper.handleWithoutMapping(result);
    }

    public UserResponseDto findUserByEmail(FindUserByEmailRequestDto dto) {
        Result<Optional<UserEntity>> result = userRepo.findByEmail(dto.getEmail());
        return ResultHelper.handle(result, opt -> opt.map(UserResponseDto::fromDomain)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,
                        "User not found for email: " + dto.getEmail())));
    }
}
