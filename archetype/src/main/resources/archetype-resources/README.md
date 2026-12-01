#set( $symbol_pound = '#' )
# ${artifactId}

A Spring Boot starting point for new projects: **Hexagonal Architecture
(Ports & Adapters)** blended with Onion Architecture ideas, where **each
domain is the unit of layering**. `user` and `product` each carry their own
complete `domain` / `application` / `infrastructure` stack, instead of one
shared layering around the whole project. Java counterpart to a NestJS
hexagonal-architecture template; see `specs/future/spec_initial.md` for the
design rationale.

Good fit for multi-domain projects where you want clear boundaries between
business domains today, and the option to split a domain out into its own
service later without untangling shared layers first.

${symbol_pound}${symbol_pound} Design Principles

- **Domain is the unit of layering, not the project.** `product/domain`,
  `product/application`, `product/infrastructure` are self-contained, and
  `user` has its own identical trio. This is the one thing this template
  does differently from `java-clean-arch-template`, which wraps one
  `domain`/`application`/`infrastructure` split around the entire project.
- **Port / Adapter:** `domain/port/*Port.java` defines the contract (e.g.
  `ProductRepositoryPort extends Repository<ProductEntity>`), and
  `infrastructure/adapter/*Adapter.java` implements it and is injected into
  the domain's `@Service` by type, Spring-style (no manual DI tokens).
- **Domain entity vs. JPA entity.** `domain/entity/ProductEntity.java` is a
  plain POJO with no persistence annotations, while `infrastructure/entity/ProductJpaEntity.java`
  carries `@Entity`/`@Table`/`@Column`. A dedicated mapper converts between
  them so JPA never leaks into the domain layer.
- **Application service replaces use-case classes.** One `@Service` per
  domain (`ProductService`, `UserService`) holds every operation for that
  domain, rather than one class per use case.
- **Cross-domain calls go through the other domain's `@Service`.** For
  example, `ProductService.userWithProduct(...)` injects `UserService`
  directly (see `ProductController`'s `POST /api/products/user-with-product/{userId}`)
  instead of going through the other domain's port/repository or an event bus.

${symbol_pound}${symbol_pound} Project Structure

```
${package}/
├── Application.java
├── config/
│   ├── AppConfig.java
│   └── datasource/DataSourceFactory.java   per-profile DataSource @Bean (h2/postgres/mysql)
├── infrastructure/persistence/DatabaseConfig.java   global, non-domain-specific JPA wiring
├── shared/
│   ├── core/          Result<T>, ResultHelper
│   ├── dto/            ApiResponseDto<T>, CoreRequestDto<T>
│   ├── exception/      BusinessException, GlobalExceptionHandler
│   ├── interceptor/     ResponseWrappingAdvice
│   ├── repository/     Repository<T> — the common Port contract
│   └── logger/          LoggerService
├── user/
│   ├── domain/{entity,port}
│   ├── application/{dto,UserService.java}
│   ├── infrastructure/{entity,repository,mapper,adapter}
│   ├── UserController.java
│   └── UserModuleConfig.java
└── product/                                 same shape as user, plus the cross-domain call
```

See [`docs/architecture.md`](docs/architecture.md) for the full package map
and design-pattern rationale, and [`docs/domain.md`](docs/domain.md) for the
User/Product domain model.

${symbol_pound}${symbol_pound} Creating a New Project From This Template

Two ways to do this: a shell script, or a standard Maven archetype.

**Shell script** (more thorough renaming: PascalCase class name, DB name in
Docker Compose too):

```bash
scripts/new-project.sh <target-dir> <new-package> <new-artifact-id>

# example
scripts/new-project.sh ../billing-service com.acme.billing billing-service
```

Pass `--dry-run` to preview the changes first. The generated project drops
`specs/`, `scripts/`, and `archetype/` (template-authoring-only) but keeps
`.github/` (CI, CodeQL, Dependabot) and `docs/`.

**Maven archetype** (standard `mvn archetype:generate` workflow; install it
locally once, then generate):

```bash
cd archetype && mvn install && cd ..

mvn archetype:generate \
  -DarchetypeGroupId=com.davidskyspace \
  -DarchetypeArtifactId=java-hex-arch-archetype \
  -DarchetypeVersion=0.0.1-SNAPSHOT \
  -DgroupId=com.acme.billing \
  -DartifactId=billing-service \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackage=com.acme.billing \
  -DinteractiveMode=false
```

${symbol_pound}${symbol_pound} Documentation

See [`docs/`](docs/) for the architecture deep-dive, domain model, and
operational runbook as the project grows.

${symbol_pound}${symbol_pound} Requirements

- Java 21
- Maven 3.9+
- Docker (only needed for the MySQL/PostgreSQL profiles and their
  Testcontainers-based integration tests)

${symbol_pound}${symbol_pound} Running the App

Default profile is `h2` (in-memory, zero setup):

```bash
mvn spring-boot:run
```

Other profiles:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

For `mysql`/`postgres`, provide connection details via env vars (`DB_HOST`,
`DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) or just use the matching
Docker Compose file below, which wires a local database for you.

Once running (default port `3000`, override with `SERVER_PORT`):

- API base: http://localhost:3000/api
- H2 console (h2 profile only): http://localhost:3000/h2-console

${symbol_pound}${symbol_pound} Running with Docker Compose

```bash
docker compose -f docker-compose.h2.yml up           # app only, embedded H2
docker compose -f docker-compose.mysql.yml up         # app + MySQL
docker compose -f docker-compose.postgresql.yml up    # app + PostgreSQL
```

${symbol_pound}${symbol_pound} API Overview

Every response is wrapped as `{ success, message, data, timestamp }` by
`ResponseWrappingAdvice`.

| Method | Path                                      | Description                                  |
| ------ | ----------------------------------------- | --------------------------------------------- |
| GET    | /api/users                                | List users                                    |
| GET    | /api/users/{id}                           | Get a user                                    |
| GET    | /api/users/by-email?email=...             | Find a user by email                          |
| POST   | /api/users                                | Create a user                                 |
| PUT    | /api/users/{id}                           | Update a user                                 |
| DELETE | /api/users/{id}                           | Delete a user                                 |
| GET    | /api/products                             | List products                                 |
| GET    | /api/products/{id}                        | Get a product                                 |
| POST   | /api/products                             | Create a product                              |
| PUT    | /api/products/{id}                        | Update a product                              |
| DELETE | /api/products/{id}                        | Delete a product                              |
| POST   | /api/products/user-with-product/{userId}  | Cross-domain example: product + user together |

${symbol_pound}${symbol_pound} Testing

```bash
mvn test       # unit tests + e2e tests (h2 profile)
mvn verify     # also runs Testcontainers integration tests for mysql/postgres (needs Docker)
```

- `ApplicationTests`: Spring context smoke test.
- `UserServiceTest` / `ProductServiceTest`: Mockito unit tests against the
  `*RepositoryPort` interfaces, no Spring context.
- `UserRepositoryAdapterTest` / `ProductRepositoryAdapterTest`: persistence
  tests for each domain's adapter against the JPA repository.
- `UserControllerE2ETest` / `ProductControllerE2ETest`: `@SpringBootTest`
  end-to-end tests over the full controller → service → repository chain.
- `MysqlDataSourceIntegrationTest` / `PostgresDataSourceIntegrationTest` spin
  up real MySQL/PostgreSQL containers via Testcontainers and verify
  `DataSourceFactory` actually connects and persists data.

${symbol_pound}${symbol_pound} License

[MIT](LICENSE) © 2026 Ta-Wei Lin

See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), [CONTRIBUTING.md](CONTRIBUTING.md),
and [SECURITY.md](SECURITY.md) for community and security policies.

Contact: [Ta-Wei Lin — LinkedIn](https://www.linkedin.com/in/da-wei-lin-689a35107/)
