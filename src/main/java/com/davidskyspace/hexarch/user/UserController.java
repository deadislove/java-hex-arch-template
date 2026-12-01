package com.davidskyspace.hexarch.user;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.davidskyspace.hexarch.shared.exception.BusinessException;
import com.davidskyspace.hexarch.user.application.UserService;
import com.davidskyspace.hexarch.user.application.dto.request.CreateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.request.FindUserByEmailRequestDto;
import com.davidskyspace.hexarch.user.application.dto.request.UpdateUserRequestDto;
import com.davidskyspace.hexarch.user.application.dto.response.UserResponseDto;

/**
 * Lives directly in the domain package root rather than under a separate
 * {@code interfaces/http} folder, matching the NestJS template's placement of
 * {@code user.controller.ts} next to {@code user.module.ts} (spec section 2).
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponseDto> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserResponseDto getUser(@PathVariable Long id) {
        if (id == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "id can not equal to 0.");
        }
        return userService.getUser(id);
    }

    @GetMapping("/by-email")
    public UserResponseDto getUserByEmail(@RequestParam String email) {
        return userService.findUserByEmail(new FindUserByEmailRequestDto(email));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto create(@Valid @RequestBody CreateUserRequestDto dto) {
        return userService.createUser(dto);
    }

    @PutMapping("/{id}")
    public UserResponseDto updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequestDto dto) {
        if (!id.equals(dto.getId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Parameter ID must equal to request model info.");
        }
        return userService.updateUser(dto);
    }

    @DeleteMapping("/{id}")
    public boolean deleteUser(@PathVariable Long id) {
        if (id == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Parameter ID can't equal to 0");
        }
        return userService.deleteUser(id);
    }
}
