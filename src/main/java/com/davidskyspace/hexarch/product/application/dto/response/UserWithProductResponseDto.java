package com.davidskyspace.hexarch.product.application.dto.response;

/**
 * Equivalent to the NestJS template's {@code UserWithProductResponseModel}:
 *
 * <pre>
 * export class UserWithProductResponseModel {
 *     user: UserResponseModel | UserResponseModel[]
 *     products: ProductResponseModel | ProductResponseModel[]
 * }
 * </pre>
 *
 * Both fields are deliberately {@code Object}, a direct port of the TypeScript union
 * type: {@code ProductService.userWithProduct} (spec section 3.2) can return either a
 * single response DTO or a list, depending on the id supplied, exactly as the NestJS
 * version does.
 */
public class UserWithProductResponseDto {

    private Object user;
    private Object products;

    public Object getUser() {
        return user;
    }

    public void setUser(Object user) {
        this.user = user;
    }

    public Object getProducts() {
        return products;
    }

    public void setProducts(Object products) {
        this.products = products;
    }
}
