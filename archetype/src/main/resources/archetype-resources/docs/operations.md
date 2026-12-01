#set( $symbol_pound = '#' )
# Operations Guide

[`architecture.md`](./architecture.md) explains how the code is shaped. This document covers what you need to actually run it: configuration, profiles, credentials, logging.

${symbol_pound}${symbol_pound} Creating a new project from this template

Two options; both are described in full in the [README](../README.md#creating-a-new-project-from-this-template).

${symbol_pound}${symbol_pound}${symbol_pound} Shell script

```
git clone <this-repo-url>
cd ${artifactId}
scripts/new-project.sh ../your-service com.yourcompany.yourservice your-service
```

This renames the base Java package, Maven `artifactId`/`groupId`, the Spring Boot application class, and the default database name in one pass. Pass `--dry-run` first to preview. The result is a complete, independent project: `cd ../your-service && mvn test` passes immediately under your coordinates.

${symbol_pound}${symbol_pound}${symbol_pound} Maven archetype

```
cd ${artifactId}/archetype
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

`mvn archetype:generate` resolves the archetype from your local Maven repository, not from the checkout directly, so re-run `mvn install` inside `archetype/` after pulling template changes.

${symbol_pound}${symbol_pound} Configuration reference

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

${symbol_pound}${symbol_pound} Profile selection

```
# local, no database setup required
mvn spring-boot:run

# against a real Postgres
SPRING_PROFILES_ACTIVE=postgres DB_HOST=localhost DB_PORT=5432 DB_NAME=hexarch DB_USERNAME=hexarch DB_PASSWORD=hexarch mvn spring-boot:run
```

`SPRING_PROFILES_ACTIVE` picks both which `@Bean` in `DataSourceFactory` runs and which `spring.config.activate.on-profile` block in `application.yml` supplies connection defaults; the two are meant to be edited together.

${symbol_pound}${symbol_pound} Running with Docker Compose

```
docker compose -f docker-compose.h2.yml up           # app only, embedded H2
docker compose -f docker-compose.mysql.yml up         # app + MySQL
docker compose -f docker-compose.postgresql.yml up    # app + PostgreSQL
```

Each compose file is a local/dev convenience; don't carry its baked-in `app`/`app` credentials into a shared environment.

${symbol_pound}${symbol_pound} Building something you can deploy

```
mvn clean package
java -jar target/${artifactId}-*.jar
```

or, for a container image:

```
docker build -t ${artifactId} .
```

`Dockerfile` is a two-stage build (`maven:3.9-eclipse-temurin-21` to compile, `eclipse-temurin:21-jre-alpine` to run), so the shipped image doesn't carry a JDK or Maven install. The app listens on port 3000 inside the container regardless of what you map it to on the host.

${symbol_pound}${symbol_pound} Logging

Logback writes to both stdout (`CONSOLE` appender) and a rolling file (`FILE` appender) under `${symbol_dollar}{LOG_DIR:-logs}`, see `logback-spring.xml`. The file appender rotates daily into `logs/application-YYYY-MM-DD.log` and keeps 14 days of history, matching the NestJS template's `winston-daily-rotate-file` setup (spec section 4). `LoggerService` (`shared/logger`) is the one place application code should log through, rather than grabbing SLF4J directly, so every call site shares the same format.

${symbol_pound}${symbol_pound} Troubleshooting

**Build fails on an unexpected JDK.** This template targets Java 21. If `mvn -v` doesn't say 21, fix `JAVA_HOME` for the current session:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
```

**`mvn test -Dgroups=integration` hangs or fails immediately.** That test run needs a Docker daemon (Testcontainers pulls and starts real MySQL/PostgreSQL containers). Confirm `docker ps` works before blaming the test.

**App starts but every request to a `postgres`/`mysql` profile fails with a driver or connection error.** Confirm the active profile matches a database that's actually reachable. `SPRING_PROFILES_ACTIVE` and the `DB_*` variables have to agree with each other and with what's actually running.
