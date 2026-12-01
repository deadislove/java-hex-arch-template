package com.davidskyspace.hexarch.user.application.dto.response;

import com.davidskyspace.hexarch.user.domain.entity.UserEntity;

/**
 * Equivalent to the NestJS template's {@code UserResponseModel}.
 */
public class UserResponseDto {

    private Long id;
    private String name;
    private String email;

    public UserResponseDto() {
    }

    public UserResponseDto(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public static UserResponseDto fromDomain(UserEntity entity) {
        return new UserResponseDto(entity.getId(), entity.getName(), entity.getEmail());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
