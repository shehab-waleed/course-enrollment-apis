# Configuration and Profiles

## Core idea

Configuration changes between environments; code should not.

Separate:

- **configuration** — URLs, TTLs, feature flags, CORS origins, logging levels
- **secrets** — DB passwords, JWT signing keys, API tokens

Configuration should be externalized and typed.

## Sources and precedence

Spring Boot reads configuration from sources such as:

1. command-line arguments
2. `SPRING_APPLICATION_JSON`
3. OS environment variables
4. profile-specific external config
5. profile-specific classpath config
6. base external config
7. base classpath config

Higher sources override lower sources.

## YAML

YAML groups related settings:

```yaml
spring:
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: "${SPRING_JPA_HIBERNATE_DDL_AUTO:validate}"
  datasource:
    url: "${SPRING_DATASOURCE_URL}"

app:
  jwt:
    secret: "${JWT_SECRET}"
    access-token-ttl: "${JWT_ACCESS_TOKEN_TTL:15m}"
```

Quote values containing `:` or `*`.

Database schema changes belong in Liquibase changelogs under `src/main/resources/db/changelog`, included from `db.changelog-master.yaml`. Hibernate uses `ddl-auto=validate` to verify mappings against the migrated schema instead of owning it.

## Profiles

Profiles provide environment-specific configuration:

```text
application.yml          shared defaults
application-local.yml    local development
application-test.yml     automated tests
application-prod.yml     production defaults
```

Activate a profile:

```bash
SPRING_PROFILES_ACTIVE=local
```

or in IntelliJ:

- Active profiles field: `local`
- or program argument: `--spring.profiles.active=local`
- or env: `SPRING_PROFILES_ACTIVE=local`

## `.env` is not Spring Boot config

`.env` is commonly used by Docker Compose, not Spring Boot.

- Compose reads `.env` for `${VAR}` interpolation.
- Compose passes values into containers via `environment:`.
- `./mvnw spring-boot:run` and `java -jar` do not automatically read `.env`.
- Spring Boot reads OS env vars and Spring config files.

For local runs, use:

- environment variables in the run configuration, or
- an ignored local profile file

## Local profile files

Keep local secrets out of version control:

```gitignore
application-local.*
application-*.local.*
.env
```

An external `application-local.yml` in the project root is loaded when the `local` profile is active, and is not packaged into the JAR.

## Typed configuration

Prefer `@ConfigurationProperties` records over scattered `@Value`:

```java
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank String secret,
        @NotNull Duration accessTokenTtl,
        @NotNull Duration refreshTokenTtl
) {
    @AssertTrue
    public boolean isAccessTokenTtlPositive() {
        return accessTokenTtl != null && !accessTokenTtl.isNegative() && !accessTokenTtl.isZero();
    }
}
```

Benefits:

- compile-time typed fields
- validation at startup
- easy testing
- no stringly-typed property names scattered through code

Enable scanning with `@ConfigurationPropertiesScan`.

## Fail fast

Validate critical configuration at startup:

- JWT secret length/format
- token TTL positive
- cron expression not blank
- required database settings

Failing at startup is better than failing on the first request.

## Secrets in production

- Do not commit secrets.
- Avoid baking `.env` or local config files into images.
- Use environment variables only when platform secret storage is unavailable.
- Prefer a secret manager or mounted secret files.
- Rotate secrets.
- Keep `.env.example` with placeholders, never real values.

## Common pitfalls

- hardcoded secrets or passwords
- `.env` not loaded because Spring Boot does not read it
- no active profile, so local properties are ignored
- config file outside working directory or package path
- changing config without validating it
- using prod credentials in tests
- exposing local config in the built JAR

## Related docs

- [Authentication and JWT](authentication-and-jwt.md)
- [Refresh token invalidation](refresh-token-invalidation.md)
- [Integration testing](integration-testing.md)
- [Back to index](README.md)
