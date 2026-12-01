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
 * Application service for the User domain, equivalent to the NestJS template's
 * {@code users/application/user.service.ts}. A single {@code @Service} carries every
 * operation rather than one use-case class per operation (spec section 3.2) — the
 * design choice that most distinguishes this architecture from
 * {@code java-clean-arch-template}.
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
     * Mirrors the NestJS template's {@code UserService.findAll(id = 0)}, whose return
     * type is the TypeScript union {@code UserResponseModel | UserResponseModel[]}:
     * {@code id == 0} (or {@code null}) returns every user, any other id returns a
     * single user. {@code ProductService.userWithProduct} calls this directly (spec
     * section 3.2) exactly as the NestJS version does, so the ambiguous return type is
     * kept here as {@code Object} rather than forcing an artificial Java-only shape
     * onto a cross-domain call the spec defines in terms of the NestJS behavior.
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
