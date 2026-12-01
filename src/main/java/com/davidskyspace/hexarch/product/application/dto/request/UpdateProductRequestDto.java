package com.davidskyspace.hexarch.product.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Equivalent to the NestJS template's {@code UpdateProductRequestModel}.
 */
public class UpdateProductRequestDto {

    @NotNull(message = "id must not be null")
    private Long id;

    @NotBlank(message = "name must not be blank")
    private String name;

    private String description;

    @NotNull(message = "price must not be null")
    @DecimalMin(value = "0.0", message = "price must not be negative")
    private BigDecimal price;

    private Integer stock;

    private String category;

    private boolean isActive;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }
}
