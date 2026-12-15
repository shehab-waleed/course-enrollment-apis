# Exception Handling

## Core idea

Exceptions carry failure details from the layer where they occur to the layer that maps them to an HTTP response.

A good design has:

- a small, consistent exception hierarchy
- one centralized mapping to HTTP responses
- no business `try/catch` scattered across controllers
- safe messages for clients and detailed logs for operators

## Checked versus unchecked

Unchecked exceptions (`RuntimeException`) are generally preferred for application/domain failures in Spring applications.

Reasons:

- no `throws` noise across service signatures
- Spring transactions roll back on unchecked exceptions by default
- controllers do not need to catch implementation details

Checked exceptions are useful when the caller is expected to recover in code, which is rare for HTTP business failures.

## Exception hierarchy

A base exception makes handling predictable:

```java
public abstract class ApiException extends RuntimeException {
    protected ApiException(String message) {
        super(message);
    }
}
```

Specific subclasses carry meaning:

```text
CourseNotFound
EnrollmentNotFound
UserNotFound
CourseCannotBePublished
CourseCapacityReached
EmailOrUsernameIsNotUnique
AuthenticationFailed
```

Avoid:

- throwing raw `Exception` or `Throwable`
- using one exception for unrelated rules
- empty exception messages
- leaking internal stack traces to clients

## Centralized handling

`@RestControllerAdvice` converts exceptions into HTTP responses in one place.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CourseNotFoundException.class)
    public ProblemDetail handleNotFound(CourseNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
    }
}
```

Controllers should stay thin and let the advice map failures.

## `ProblemDetail`

Spring's `ProblemDetail` provides a standard RFC 7807-style error body:

```json
{
  "title": "Conflict",
  "status": 409,
  "detail": "Email or username is not unique",
  "timestamp": "2026-12-15T..."
}
```

Validation errors can add a field map:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "email": "must be a well-formed email address"
  }
}
```

## Status mapping

Typical mapping:

| Situation | Status |
|---|---|
| malformed request / validation failure | `400` |
| authentication missing or invalid | `401` |
| authenticated but forbidden | `403` |
| missing resource | `404` |
| conflict / duplicate / capacity | `409` |
| unexpected failure | `500` |

## Filter exceptions versus MVC exceptions

Exceptions inside controllers/services flow through `DispatcherServlet` and can be handled by `@RestControllerAdvice`.

Security filter failures happen before MVC and need separate handlers:

- `AuthenticationEntryPoint` → `401`
- `AccessDeniedHandler` → `403`

Both should produce the same error shape as the rest of the API.

## Logging and safety

- Log unexpected exceptions with stack traces on the server.
- Do not return stack traces, SQL, or internal identifiers in production responses.
- Error messages should be useful but safe.
- Custom exceptions should carry a clear, non-sensitive message.

## Common pitfalls

- extending `Throwable` for business errors
- mixing checked and unchecked exceptions randomly
- custom exception names that do not end in `Exception`
- returning different error bodies from filters and controllers
- putting HTTP concerns inside domain objects
- catching exceptions in controllers and losing context
- returning `200` with an error body

## Related docs

- [Authorization and ownership](authorization-and-ownership.md)
- [Bean Validation](bean-validation.md)
- [Spring transactions](spring-transactions.md)
- [Authentication and JWT](authentication-and-jwt.md)
- [Back to index](README.md)
