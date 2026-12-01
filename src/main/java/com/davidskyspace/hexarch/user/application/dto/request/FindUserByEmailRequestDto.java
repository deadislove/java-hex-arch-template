package com.davidskyspace.hexarch.user.application.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Equivalent to the NestJS template's {@code FindUserRequestModel}.
 */
public class FindUserByEmailRequestDto {

    @NotBlank(message = "email must not be blank")
    private String email;

    public FindUserByEmailRequestDto() {
    }

    public FindUserByEmailRequestDto(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
