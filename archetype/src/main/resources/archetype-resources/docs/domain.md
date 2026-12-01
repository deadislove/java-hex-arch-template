#set( $symbol_pound = '#' )
# Reference Domain

This template ships with two working domains, **User** and **Product**, so that cloning the repo gives you something that runs end to end, not just folders. Neither is a real product's domain model. Read how they're built, then replace them with whatever your actual business tracks.

${symbol_pound}${symbol_pound} Why two domains, and why Product calls User

A single domain would prove the per-domain `domain`/`application`/`infrastructure` shape is repeatable, but not this architecture's other defining trait: domains are allowed to call each other's `Service` directly. `Product` depends on `User`: `ProductService.userWithProduct(...)` injects `UserService` and calls `userService.findAll(id)`, the same thing the NestJS reference template does (`product.module.ts` imports `UserModule.register()`). The spec names this the architecture's deliberate alternative to an event bus or API gateway for cross-domain reads. `User` has no dependency back on `Product`; the direction is one-way.

${symbol_pound}${symbol_pound} User

A `User` is an account identifier: a name and an email address, nothing else.

Invariants enforced at the persistence layer (`UserJpaEntity`, see `infrastructure/entity`):

- `email` is unique.
- Both `name` and `email` are required (`@NotBlank`/`@Email` on `CreateUserRequestDto`/`UpdateUserRequestDto`).

What's deliberately absent, same reasoning as the other templates in this family:

- **No password or credential handling.** Authentication is its own concern with its own security review surface. Wire in whatever your organization already trusts instead of inheriting a half-implemented version from this template.
- **No roles or permissions.**
- **No soft delete, audit trail, or versioning.** `UserService.deleteUser` does a hard delete.

${symbol_pound}${symbol_pound} Product

A `Product` is a catalog entry: a name, an optional description, a price, stock, category, and an active flag.

Invariants:

- `name` is required.
- `price` is required and non-negative (`@DecimalMin(0.0)` on `CreateProductRequestDto`/`UpdateProductRequestDto`). There is no currency field; the template assumes a single-currency catalog.

What's deliberately absent:

- **No inventory reservation/concurrency handling** for `stock`. That's a different bounded context with its own consistency requirements.
- **No variants or pricing tiers.**

${symbol_pound}${symbol_pound} The cross-domain endpoint

`POST /api/products/user-with-product/{userId}` (`ProductController.getProductWithUser`, equivalent to the NestJS template's `POST /product/userwithproduct/:userId`) exists purely to demonstrate the cross-domain call pattern, not to model a real catalog feature:

- It validates the path `userId` matches the request body's `id`, same as the sibling update endpoints do.
- `ProductService.userWithProduct` looks up the user via the injected `UserService`, looks up the full product catalog via its own `ProductRepositoryPort`, and returns both in `UserWithProductResponseDto`. That DTO's `user`/`products` fields are typed `Object` on purpose: a direct port of the NestJS template's `UserResponseModel | UserResponseModel[]` union type, since `UserService.findAll(id)`/`ProductService.findAll(id)` return either a single response DTO or a list depending on whether `id` is `0`.

${symbol_pound}${symbol_pound} What to do with this

If you're adopting this template for an actual system, don't extend `User` or `Product` to fit your domain. Delete them once you understand the pattern (mechanical steps in [`architecture.md`](./architecture.md#adding-a-new-domain)) and build your own domains from scratch following the same per-domain three-layer shape. The one idea worth keeping regardless of your actual domain: each domain's `domain` package stays framework-free, and cross-domain reads go through the other domain's `Service`, not through reaching into its `infrastructure` or `domain.port` directly.
