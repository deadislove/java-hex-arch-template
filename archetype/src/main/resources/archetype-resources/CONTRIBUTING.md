# Contributing to java-hex-arch-template

Thanks for your interest in contributing. This project is a template, so
contributions should keep its core goal in mind: each domain module
(`user`, `product`, ...) is a **self-contained hexagon** with its own
`domain`/`application`/`infrastructure` layers, independent of the others.
See `specs/future/spec_initial.md` for the design rationale before
proposing architectural changes.

## Code of Conduct

This project follows the [Code of Conduct](CODE_OF_CONDUCT.md). By
participating, you agree to uphold it.

## How to Contribute

### Reporting Bugs

Open an issue with:

- A clear, descriptive title
- Steps to reproduce
- Expected vs. actual behavior
- Environment details (Java version, build profile used — `h2`/`mysql`/`postgres`)

### Suggesting Enhancements

Open an issue describing the use case and why it fits this template's
Hexagonal/Ports-and-Adapters positioning (see sections 1–3 of the spec).
Proposals that collapse the per-domain `domain`/`application`/
`infrastructure` split (e.g. toward a flat Modular Monolith style) are
likely out of scope — that's what the Modular Monolith template sibling is
for.

### Pull Requests

1. Fork the repository and create a branch from `main`.
2. Keep each domain package (`<domain>/domain`, `<domain>/application`,
   `<domain>/infrastructure`) self-contained:
   - `domain/port/*Port.java` defines the contract; `infrastructure/adapter/*Adapter.java`
     implements it. Don't let `application` or `domain` depend on
     `infrastructure` types directly.
   - Keep the domain entity (`domain/entity/*Entity.java`, a plain POJO) and
     the JPA entity (`infrastructure/entity/*JpaEntity.java`) separate; map
     between them with a dedicated mapper.
   - Cross-domain calls go through the other domain's `@Service`
     (exposed via its `XxxModuleConfig`), not through its repository/port.
3. Add or update tests:
   - Unit tests with Mockito for `*Service` classes, mocking the port
     interfaces (no Spring context required)
   - A smoke test if you add a new top-level endpoint
   - If you touch `config/datasource` or an adapter, add/update the
     relevant persistence/Testcontainers integration test
4. Make sure the build passes:
   ```bash
   mvn verify
   ```
   (Testcontainers-based tests require a local Docker daemon.)
5. Open a PR describing what changed and why. Link any related issue.

### Commit Messages

Use clear, imperative commit messages (e.g. `Add product stock validation`,
not `fixed stuff`).

## Development Setup

```bash
mvn spring-boot:run                      # runs with the h2 profile (default)
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

See `README.md` for full setup instructions, including Docker Compose usage.

## Questions

Reach out to the maintainer, Ta-Wei Lin, via
[LinkedIn](https://www.linkedin.com/in/da-wei-lin-689a35107/).
