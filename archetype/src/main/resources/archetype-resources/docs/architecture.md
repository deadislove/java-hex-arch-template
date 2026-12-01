#set( $symbol_pound = '#' )
# Architecture

This is a Spring Boot implementation of Hexagonal Architecture (Ports & Adapters) blended with Onion Architecture ideas, ported from `nestJS-hexagonal-architecture-template`. The organizing unit is **the domain**, not the layer: `user` and `product` each carry their own complete `domain` / `application` / `infrastructure` stack, high cohesion inside a domain, low coupling between domains. `java-clean-arch-template` does this differently, putting one `domain`/`application`/`infrastructure` split around the whole project instead of one per domain; see the spec's "與其他模板的關鍵差異" section for the full comparison.

${symbol_pound}${symbol_pound} Package map

```
${package}/
├── Application.java
├── config/
│   ├── AppConfig.java
│   └── datasource/DataSourceFactory.java     explicit per-profile DataSource @Bean (h2/postgres/mysql)
├── infrastructure/persistence/DatabaseConfig.java   global, non-domain-specific JPA wiring
├── shared/
│   ├── core/            Result<T>, ResultHelper
│   ├── dto/              ApiResponseDto<T>, CoreRequestDto<T>
│   ├── exception/        BusinessException, GlobalExceptionHandler
│   ├── interceptor/       ResponseWrappingAdvice
│   ├── repository/       Repository<T> — the common Port contract
│   ├── logger/            LoggerService
│   └── util/              (empty for now, see package-info)
├── user/
│   ├── domain/{entity,port}
│   ├── application/{dto,UserService.java}
│   ├── infrastructure/{entity,repository,mapper,adapter}
│   ├── UserController.java
│   └── UserModuleConfig.java
└── product/                                   same shape as user, plus the cross-domain call
```

Each domain's three sub-packages have the dependency direction Hexagonal Architecture requires: `application` depends on `domain` (specifically, on the domain's `port` interfaces), `infrastructure` depends on `domain` and implements its ports, and `domain` depends on nothing in this codebase. `UserController` and `UserModuleConfig` sit at the domain's package root rather than under their own `interfaces/http` folder, matching the NestJS template's placement of `user.controller.ts` next to `user.module.ts` instead of in a separate interfaces layer.

${symbol_pound}${symbol_pound} Core patterns

${symbol_pound}${symbol_pound}${symbol_pound} Port / Adapter

`domain/port/UserRepositoryPort.java` extends `shared.repository.Repository<UserEntity>`, the common contract every domain's Port shares. `infrastructure/adapter/UserRepositoryAdapter.java` implements it and is the only class that talks to `UserJpaRepository` (Spring Data JPA). `UserService` depends on the `UserRepositoryPort` interface, never on the adapter or the JPA repository directly. Spring resolves which bean satisfies that interface by type; no DI token string is needed, unlike the NestJS template's `@Inject('IUserRepositoryPort')`.

${symbol_pound}${symbol_pound}${symbol_pound} Application `Service` instead of one use-case class per operation

Unlike `java-clean-arch-template` (one class per operation: `CreateUserUseCase`, `GetUserUseCase`, ...), this template has a single `@Service` per domain (`UserService`, `ProductService`) carrying every operation as a method. Fewer files, at the cost of a service that accumulates responsibilities over time in a way one-class-per-use-case doesn't.

${symbol_pound}${symbol_pound}${symbol_pound} Cross-domain calls: inject the other domain's Service directly

`ProductService` takes a `UserService` in its constructor and calls `userService.findAll(id)` from `ProductService.userWithProduct(...)` (see `product/application/ProductService.java`). No event bus, no API gateway, same as `ProductModule.register()` importing `UserModule.register()` in the NestJS template. `ProductModuleConfig` documents the same dependency with `@Import(UserModuleConfig.class)`.

This couples Product to User's public API surface (spec section 7's TODO list flags it explicitly). If that coupling becomes a problem, the spec's suggested escape hatch is `ApplicationEventPublisher` or a facade layer; neither is implemented here since the point of this example is to show the direct-injection approach.

${symbol_pound}${symbol_pound}${symbol_pound} `Result<T>` + `ResultHelper`: errors as values, uniformly unwrapped

Ports and the domain-facing side of application services return `Result<T>` (success/failure plus a value or a list of error strings) instead of throwing for expected failures. `ResultHelper.handle(result, mapper)` / `handleWithoutMapping(result)` is the one place that turns a failed `Result` into a thrown `BusinessException(HttpStatus, errors)`, so `UserService`/`ProductService` methods never repeat the same `if (result.isFailure()) { ... }` branch. `GlobalExceptionHandler` catches `BusinessException` and shapes it into the same `ApiResponseDto` envelope every other response uses.

${symbol_pound}${symbol_pound}${symbol_pound} Two response-shaping classes, two different jobs

`ResponseWrappingAdvice` (`shared/interceptor`, a `ResponseBodyAdvice<Object>`) wraps every *successful* controller return value in `ApiResponseDto.success(data)`. `GlobalExceptionHandler` (`shared/exception`, `@RestControllerAdvice` + `@ExceptionHandler`) shapes every *thrown* exception (`BusinessException`, bean-validation failures, anything unexpected) into `ApiResponseDto.fail(errors)`. A thrown exception never reaches `ResponseWrappingAdvice`'s `beforeBodyWrite`, which is why these are two classes instead of one.

${symbol_pound}${symbol_pound}${symbol_pound} Dual entities: domain vs. JPA

`user/domain/entity/UserEntity.java` is a plain POJO with no `jakarta.persistence.*` import. `user/infrastructure/entity/UserJpaEntity.java` carries `@Entity`/`@Table`/`@Column`. `UserEntityMapper` (hand-written here; the spec also allows MapStruct) is the only class that sees both. This is the same separation `java-clean-arch-template` uses and the same TypeORM-entity-separate-from-domain-entity principle the NestJS template follows.

${symbol_pound}${symbol_pound}${symbol_pound} `DataSourceFactory`: explicit profile-to-datasource mapping

One `@Bean` per `@Profile("h2"|"postgres"|"mysql")` in `config/datasource/DataSourceFactory.java`, each building a `DataSource` by hand from `spring.datasource.*` properties. Defining the bean yourself disables the autoconfigured one for that profile. `infrastructure/persistence/DatabaseConfig.java` adds `@EnableJpaRepositories`/`@EntityScan` rooted at `${package}`, making explicit what Spring Boot's component scan already does implicitly: every domain's JPA entities and repositories are picked up with no central registration file, mirroring the NestJS template's dynamic TypeORM entity loading.

${symbol_pound}${symbol_pound}${symbol_pound} `XxxModuleConfig`: the closest thing to a NestJS `@Module`

Spring has no `@Module` construct with explicit `providers`/`exports`. `UserModuleConfig` and `ProductModuleConfig` are `@Configuration` classes that stand in for that boundary. They don't re-declare `UserController`/`UserService`/`UserRepositoryAdapter` as beans (component scanning already registered those via `@RestController`/`@Service`/`@Component`), but they do wire each domain's hand-written mapper bean explicitly, and `ProductModuleConfig`'s `@Import(UserModuleConfig.class)` documents the same cross-domain dependency the NestJS template declares via `imports: [UserModule.register()]`.

${symbol_pound}${symbol_pound} Testing strategy

| Layer | Example | What it proves |
|---|---|---|
| Application unit test | `UserServiceTest`, `ProductServiceTest` | Business logic is correct, with Mockito standing in for `UserRepositoryPort` / `ProductRepositoryPort` / `UserService`. No `@SpringBootTest`, no Spring context starts at all. |
| Persistence integration test | `UserRepositoryAdapterTest`, `ProductRepositoryAdapterTest` | The adapter's JPA mapping and queries work, using `@DataJpaTest` against embedded H2. |
| End-to-end test | `UserControllerE2ETest`, `ProductControllerE2ETest` | A real HTTP request round-trips through the whole stack via `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `TestRestTemplate`, including the cross-domain `/api/products/user-with-product/{userId}` endpoint. |
| Testcontainers integration test | `PostgresDataSourceIntegrationTest`, `MysqlDataSourceIntegrationTest` | `DataSourceFactory`'s `postgres`/`mysql` beans actually connect and persist against real containers. Tagged `@Tag("integration")` and excluded from the default `mvn test` run (`maven-surefire-plugin`'s `excludedGroups=integration`); run with `mvn test -Dgroups=integration`. |

${symbol_pound}${symbol_pound} Adding a new domain

To add a domain (call it `Order`) following the same shape as `User`/`Product`:

1. `order/domain/entity/OrderEntity.java` (plain POJO) and `order/domain/port/OrderRepositoryPort.java` (`extends Repository<OrderEntity>`).
2. `order/application/dto/{request,response}/` and `order/application/OrderService.java` (one `@Service`, constructor-injected with `OrderRepositoryPort`, plus any other domain's `Service` it needs to call directly).
3. `order/infrastructure/entity/OrderJpaEntity.java`, `infrastructure/repository/OrderJpaRepository.java` (`extends JpaRepository<OrderJpaEntity, Long>`), `infrastructure/mapper/OrderEntityMapper.java`, `infrastructure/adapter/OrderRepositoryAdapter.java` (implements `OrderRepositoryPort`).
4. `order/OrderController.java` and `order/OrderModuleConfig.java` at the domain's package root.
5. Write the `OrderServiceTest` unit test first; it only needs step 2 to exist.

If adding `Order` means reaching into `User` or `Product` internals (their `domain`/`infrastructure` packages) rather than calling their `Service` the way `ProductService` calls `UserService`, something is coupled that shouldn't be.
