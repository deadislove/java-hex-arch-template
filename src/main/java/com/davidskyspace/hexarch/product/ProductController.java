package com.davidskyspace.hexarch.product;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.davidskyspace.hexarch.product.application.ProductService;
import com.davidskyspace.hexarch.product.application.dto.request.CreateProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.request.UpdateProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.request.UserWithProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.response.ProductResponseDto;
import com.davidskyspace.hexarch.product.application.dto.response.UserWithProductResponseDto;
import com.davidskyspace.hexarch.shared.exception.BusinessException;

/**
 * Lives directly in the domain package root rather than under a separate
 * {@code interfaces/http} folder, matching the NestJS template's placement of
 * {@code product.controller.ts} next to {@code product.module.ts} (spec section 2).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponseDto> getProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductResponseDto getProduct(@PathVariable Long id) {
        if (id == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "id can not equal to 0.");
        }
        return productService.getProduct(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDto create(@Valid @RequestBody CreateProductRequestDto dto) {
        return productService.createProduct(dto);
    }

    @PutMapping("/{id}")
    public ProductResponseDto updateProduct(@PathVariable Long id, @Valid @RequestBody UpdateProductRequestDto dto) {
        if (!id.equals(dto.getId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Parameter ID must equal to request model info.");
        }
        return productService.updateProduct(dto);
    }

    @DeleteMapping("/{id}")
    public boolean deleteProduct(@PathVariable Long id) {
        if (id == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Parameter ID can't equal to 0");
        }
        return productService.deleteProduct(id);
    }

    /**
     * Worked example of the cross-domain call from spec section 3.2: equivalent to the
     * NestJS template's {@code POST /product/userwithproduct/:userId}.
     */
    @PostMapping("/user-with-product/{userId}")
    public UserWithProductResponseDto getProductWithUser(@PathVariable Long userId,
            @Valid @RequestBody UserWithProductRequestDto dto) {
        if (!userId.equals(dto.getId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Parameter ID must equal to request model info.");
        }
        return productService.userWithProduct(dto);
    }
}
