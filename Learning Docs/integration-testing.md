# Integration Testing

## Core idea

Unit tests verify isolated logic. Integration tests verify components working together through real boundaries such as HTTP, security filters, validation, services, transactions, and the database.

A healthy test strategy has layers:

```text
unit tests          fast, isolated business rules
slice tests         web/JPA slices
integration tests   full request path with test database
end-to-end tests    deployed system
```

## What an API integration test covers

For a Spring Boot REST API:

```text
MockMvc
  -> security filters
  -> controller
  -> validation
  -> service
  -> transaction
  -> repository
  -> database
```

This catches wiring, security, serialization, transaction, and persistence issues that unit tests miss.

## Test organization

Organize by behavior or feature:

```text
auth/
  AuthApiIntegrationTest
  RefreshTokenCleanupIntegrationTest
course/
  CourseApiIntegrationTest
enrollment/
  EnrollmentApiIntegrationTest
security/
  UserAccessApiIntegrationTest
support/
  ApiIntegrationTestSupport
```

Benefits:

- easy navigation
- focused failures
- clear ownership per domain
- no giant test class

## Arrange-Act-Assert

```text
Arrange -> create users, courses, request body
Act     -> perform one HTTP request
Assert  -> verify status, body, side effects
```

Good test names describe behavior:

```java
void userCannotReadAnotherUser()
void capacityPreventsOverbooking()
```

## Test profile and database

Never point tests at production or shared databases.

Use a dedicated test profile:

```yaml
spring:
  datasource:
    url: "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1"
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    open-in-view: false
```

For database parity, Testcontainers with the production database is another strong option.

Activate with:

```java
@ActiveProfiles("test")
```

## Test isolation

Tests must not depend on each other.

Ways to isolate:

- clean tables before each test
- `@Transactional` test rollback
- separate context per test configuration
- unique identifiers per test
- no sleeps or shared mutable state

## Shared fixtures

A support base or helper class can provide:

- `MockMvc`
- repositories
- password encoder
- token generation
- request body builders
- entity factories
- cleanup

Keep helpers focused; avoid hiding important behavior inside them.

## What to test

- happy path
- validation failures
- authentication failures
- authorization/ownership failures
- state transitions
- not-found cases
- conflict/duplicate cases
- capacity/business invariants
- persistence side effects
- transaction rollback where relevant

## Testing concurrency

Concurrency tests can be flaky if poorly designed. Use:

- deterministic latches/barriers
- separate transactions/threads
- assertions on final state
- retries only when failure is expected

## CI expectations

- tests run on every push
- no external manual setup required
- no real secrets
- fast enough for feedback
- failures block merge

## Common pitfalls

- only testing `contextLoads`
- using the production database
- testing controller internals instead of HTTP behavior
- assertions on only status code and not body/side effects
- shared state between tests
- hidden sleeps
- one giant test class
- testing implementation details instead of behavior

## Related docs

- [Bean Validation](bean-validation.md)
- [Authorization and ownership](authorization-and-ownership.md)
- [Configuration and profiles](configuration-and-profiles.md)
- [Back to index](README.md)
