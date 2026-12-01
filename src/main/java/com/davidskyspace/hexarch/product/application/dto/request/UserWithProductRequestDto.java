package com.davidskyspace.hexarch.product.application.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * Equivalent to the NestJS template's {@code UserWithProductRequestModel}, the input to
 * the cross-domain {@code ProductService.userWithProduct} call (spec section 3.2).
 */
public class UserWithProductRequestDto {

    @NotNull(message = "id must not be null")
    private Long id;

    public UserWithProductRequestDto() {
    }

    public UserWithProductRequestDto(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
