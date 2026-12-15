# Bean Validation

## Core idea

Bean Validation checks **request shape** at the boundary before business logic runs.

It answers:

- is the field present?
- is the email format valid?
- is the value within size limits?
- is the numeric value within range?

Validation is not a replacement for business rules, authorization, or concurrency control.

## Dependency

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

## Common constraints

| Constraint | Use |
|---|---|
| `@NotNull` | object must not be null |
| `@NotBlank` | string must not be null/blank |
| `@Size` | string/collection size range |
| `@Email` | email format |
| `@Min` / `@Max` | numeric bounds |
| `@DecimalMin` / `@DecimalMax` | decimal bounds |
| `@Digits` | integer/fraction digits |
| `@Pattern` | regex format |

## Request validation examples

```java
public record RegisterUserRequest(
        @NotBlank
        @Size(min = 3, max = 50)
        String username,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotBlank
        @Size(max = 100)
        String fullName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email
) {
}
```

```java
public record CreateCourseRequest(
        @NotBlank
        @Size(max = 255)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @Min(1)
        int capacity,

        @NotNull
        Long instructorId
) {
}
```

## Triggering validation

Use `@Valid` on controller request bodies or model attributes:

```java
public ResponseEntity<UserDetails> register(
        @Valid @RequestBody RegisterUserRequest request
) { ... }
```

Without `@Valid`, the annotations are not evaluated.

For `@PathVariable`/`@RequestParam` constraints, controllers need appropriate method validation.

## Validation error handling

`MethodArgumentNotValidException` can be mapped to `ProblemDetail` with per-field errors:

```java
Map<String, String> errors = exception.getBindingResult()
        .getFieldErrors()
        .stream()
        .collect(Collectors.toMap(
                FieldError::getField,
                FieldError::getDefaultMessage,
                (first, second) -> first
        ));
```

Response shape:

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

## Boundary versus domain validation

Boundary validation handles:

- nulls
- blanks
- formats
- sizes
- numeric ranges

Domain/service validation handles:

- state transitions
- ownership
- capacity
- uniqueness conflicts
- cross-entity rules

Both are needed.

## Common pitfalls

- forgetting `@Valid`
- validating entities instead of request DTOs
- relying on validation for security
- allowing unbounded strings or huge payloads
- returning one generic message with no field details
- using validation to replace database uniqueness constraints

## Related docs

- [API contracts](api-contracts-and-dtos.md)
- [Exception handling](exception-handling.md)
- [Course and enrollment rules](course-and-enrollment-rules.md)
- [Back to index](README.md)
