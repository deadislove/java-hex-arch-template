# Operations Guide

[`architecture.md`](./architecture.md) explains how the code is shaped. This document covers what you need to actually run it: configuration, profiles, credentials, logging.

## Creating a new project from this template

This repository is itself a Maven Archetype, rooted at `archetype/`.

### The one-command way

```
git clone <this-repo-url>
cd java-hex-arch-template
./create-project.sh com.yourcompany your-service com.yourcompany.yourservice
```

`create-project.sh` installs the archetype into your local Maven repository (idempotent) and then calls `mvn archetype:generate` with the right coordinates.

| Argument | Controls |
|---|---|
| `groupId` | the generated project's Maven `groupId` |
| `artifactId` | the generated project's Maven `artifactId`, jar name, `spring.application.name`, and log file name |
| `package` | the generated project's Java base package: every `.java` file under `src/main` and `src/test` gets this package instead of `com.davidskyspace.hexarch` |
| `outputDir` (optional, 4th arg) | where to create `<artifactId>/`, defaults to the current directory |
| `version` (optional, 5th arg) | the generated project's initial Maven version, defaults to `0.1.0-SNAPSHOT` |

This produces a `your-service/` directory that's a complete, independent project: `cd your-service && mvn test` passes immediately, same layering, under your coordinates.

### The manual way

```
cd java-hex-arch-template/archetype
mvn install

cd /path/to/where/you/want/the/new/project
mvn archetype:generate \
  -DarchetypeGroupId=com.davidskyspace \
  -DarchetypeArtifactId=java-hex-arch-archetype \
  -DarchetypeVersion=0.0.1-SNAPSHOT \
  -DgroupId=com.yourcompany \
  -DartifactId=your-service \
  -Dversion=0.1.0-SNAPSHOT \
  -Dpackage=com.yourcompany.yourservice \
  -DinteractiveMode=false
```

### Updating the archetype

`mvn archetype:generate` resolves the archetype from your local Maven repository, not from the checkout directly — re-run `mvn install` inside `archetype/` after pulling template changes (`create-project.sh` does this for you automatically on every run).

## Configuration reference

Every setting is an environment variable with a default baked into `application.yml`, so the app runs with zero configuration (H2, port 3000).

| Variable | Default | Used by |
|---|---|---|
| `SERVER_PORT` | `3000` | all profiles |
| `SPRING_PROFILES_ACTIVE` | `h2` | selects `h2`, `postgres`, or `mysql` |
| `DB_URL` | profile-specific | `DataSourceFactory` |
| `DB_HOST` | `localhost` | only read when building the default `DB_URL` for `postgres`/`mysql` |
| `DB_PORT` | `5432` (postgres) / `3306` (mysql) | same as above |
| `DB_NAME` | `hexarch` | same as above |
| `DB_USERNAME` | `sa` (h2) / `hexarch` (postgres, mysql) | `DataSourceFactory` |
| `DB_PASSWORD` | empty (h2) / `hexarch` (postgres, mysql) | `DataSourceFactory` |
| `DEFAULT_CATEGORY` | `default` | `AppConfig.defaultCategory` |
| `LOG_DIR` | `logs` | `logback-spring.xml` rolling file appender |

## Profile selection

```
# local, no database setup required
mvn spring-boot:run

# against a real Postgres
SPRING_PROFILES_ACTIVE=postgres DB_HOST=localhost DB_PORT=5432 DB_NAME=hexarch DB_USERNAME=hexarch DB_PASSWORD=hexarch mvn spring-boot:run
```

`SPRING_PROFILES_ACTIVE` picks both which `@Bean` in `DataSourceFactory` runs and which `spring.config.activate.on-profile` block in `application.yml` supplies connection defaults — the two are meant to be edited together.

## Running with Docker Compose

```
docker compose -f docker-compose.h2.yml up           # app only, embedded H2
docker compose -f docker-compose.mysql.yml up         # app + MySQL
docker compose -f docker-compose.postgresql.yml up    # app + PostgreSQL
```

Each compose file is a local/dev convenience; don't carry its baked-in `app`/`app` credentials into a shared environment.

## Building something you can deploy

```
mvn clean package
java -jar target/java-hex-arch-template-*.jar
```

or, for a container image:

```
docker build -t java-hex-arch-template .
```

`Dockerfile` is a two-stage build (`maven:3.9-eclipse-temurin-21` to compile, `eclipse-temurin:21-jre-alpine` to run), so the shipped image doesn't carry a JDK or Maven install. The app listens on port 3000 inside the container regardless of what you map it to on the host.

## Logging

Logback writes to both stdout (`CONSOLE` appender) and a rolling file (`FILE` appender) under `${LOG_DIR:-logs}`, see `logback-spring.xml`. The file appender rotates daily into `logs/application-YYYY-MM-DD.log` and keeps 14 days of history, matching the NestJS template's `winston-daily-rotate-file` setup (spec section 4). `LoggerService` (`shared/logger`) is the one place application code should log through, rather than grabbing SLF4J directly, so every call site shares the same format.

## Troubleshooting

**Build fails on an unexpected JDK.** This template targets Java 21. If `mvn -v` doesn't say 21, fix `JAVA_HOME` for the current session:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
```

**`mvn test -Dgroups=integration` hangs or fails immediately.** That test run needs a Docker daemon (Testcontainers pulls and starts real MySQL/PostgreSQL containers). Confirm `docker ps` works before blaming the test.

**App starts but every request to a `postgres`/`mysql` profile fails with a driver or connection error.** Confirm the active profile matches a database that's actually reachable — `SPRING_PROFILES_ACTIVE` and the `DB_*` variables have to agree with each other and with what's actually running.
