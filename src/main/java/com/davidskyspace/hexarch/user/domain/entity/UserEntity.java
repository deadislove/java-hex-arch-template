package com.davidskyspace.hexarch.user.domain.entity;

/**
 * Pure business entity: plain POJO, no JPA/Spring annotations. Equivalent to the
 * NestJS template's {@code users/domain/entities/user.entity.ts}. Kept deliberately
 * small (spec section 2's worked example): an account identifier, nothing else — no
 * password/credential handling, no roles (see {@code docs/domain.md}).
 */
public class UserEntity {

    private Long id;
    private String name;
    private String email;

    public UserEntity() {
    }

    public UserEntity(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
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
