package com.davidskyspace.hexarch.product.application;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.davidskyspace.hexarch.product.application.dto.request.CreateProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.request.UpdateProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.request.UserWithProductRequestDto;
import com.davidskyspace.hexarch.product.application.dto.response.ProductResponseDto;
import com.davidskyspace.hexarch.product.application.dto.response.UserWithProductResponseDto;
import com.davidskyspace.hexarch.product.domain.entity.ProductEntity;
import com.davidskyspace.hexarch.product.domain.port.ProductRepositoryPort;
import com.davidskyspace.hexarch.shared.core.Result;
import com.davidskyspace.hexarch.shared.core.ResultHelper;
import com.davidskyspace.hexarch.shared.exception.BusinessException;
import com.davidskyspace.hexarch.shared.logger.LoggerService;
import com.davidskyspace.hexarch.user.application.UserService;

/**
 * Application service for the Product domain, equivalent to the NestJS template's
 * {@code products/application/product.service.ts}. Demonstrates the cross-domain call
 * the spec calls out in section 3.2: {@link #userWithProduct} injects {@link UserService}
 * directly — another domain's application service — rather than going through an
 * event bus or API gateway, exactly as {@code ProductModule.register()} importing
 * {@code UserModule.register()} does in the NestJS version.
 */
@Service
public class ProductService {

    private final LoggerService logger;
    private final ProductRepositoryPort productRepo;
    private final UserService userService;

    public ProductService(LoggerService logger, ProductRepositoryPort productRepo, UserService userService) {
        this.logger = logger;
        this.productRepo = productRepo;
        this.userService = userService;
    }

    public ProductResponseDto createProduct(CreateProductRequestDto dto) {
        ProductEntity entity = new ProductEntity(null, dto.getName(), dto.getDescription(), dto.getPrice(),
                dto.getStock(), dto.getCategory(), dto.isActive(), Instant.now(), Instant.now());
        Result<ProductEntity> saved = productRepo.create(entity);
        return ResultHelper.handle(saved, ProductResponseDto::fromDomain);
    }

    public List<ProductResponseDto> getAllProducts() {
        Result<List<ProductEntity>> result = productRepo.findAll();
        return ResultHelper.handle(result, entities -> entities.stream().map(ProductResponseDto::fromDomain).toList());
    }

    public ProductResponseDto getProduct(Long id) {
        Result<Optional<ProductEntity>> result = productRepo.findOne(id);
        return ResultHelper.handle(result, opt -> opt.map(ProductResponseDto::fromDomain)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found: " + id)));
    }

    /**
     * Mirrors the NestJS template's {@code ProductService.findAll(id = 0)}: {@code id
     * == 0} (or {@code null}) returns every product, any other id returns a single
     * product. Kept as {@code Object} for the same reason as
     * {@code UserService.findAll} — see that method's Javadoc.
     */
    public Object findAll(Long id) {
        if (id == null || id == 0L) {
            return getAllProducts();
        }
        return getProduct(id);
    }

    public ProductResponseDto updateProduct(UpdateProductRequestDto dto) {
        ProductEntity entity = new ProductEntity(dto.getId(), dto.getName(), dto.getDescription(), dto.getPrice(),
                dto.getStock(), dto.getCategory(), dto.isActive(), null, Instant.now());
        Result<Optional<ProductEntity>> result = productRepo.update(dto.getId(), entity);
        return ResultHelper.handle(result, opt -> opt.map(ProductResponseDto::fromDomain)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found: " + dto.getId())),
                HttpStatus.CONFLICT);
    }

    public boolean deleteProduct(Long id) {
        Result<Boolean> result = productRepo.delete(id);
        return ResultHelper.handleWithoutMapping(result);
    }

    /**
     * Worked example of a cross-domain call (spec section 3.2): looks up a user via
     * the injected {@link UserService}, combines it with the product catalog, and
     * returns both in one response, without either domain importing the other's
     * entities or repositories directly.
     */
    public UserWithProductResponseDto userWithProduct(UserWithProductRequestDto dto) {
        logger.log("User with product function input: " + dto.getId());
        Object userData = userService.findAll(dto.getId());
        Object productData = findAll(0L);

        UserWithProductResponseDto response = new UserWithProductResponseDto();
        response.setUser(userData);
        response.setProducts(productData);
        return response;
    }
}
