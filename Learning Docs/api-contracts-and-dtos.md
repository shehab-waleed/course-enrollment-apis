# API Contracts and DTOs

## Core idea

An API contract is the agreement between server and client about:

- request paths and methods
- request body fields
- response body fields
- status codes
- date and enum formats

DTOs isolate the HTTP contract from JPA entities.

## Why DTOs instead of entities

Returning JPA entities directly causes:

- lazy-loading serialization errors
- accidental exposure of sensitive fields
- tight coupling between database schema and API
- infinite recursion with bidirectional relationships
- unstable API changes whenever entities change

Use request DTOs and response DTOs.

## Request DTOs

Request records describe accepted input:

- registration/login requests
- refresh/logout requests
- create/update requests
- filter parameters

Keep identity fields out of request bodies when they can come from the authenticated principal.

## Response DTOs

Response records contain exactly the fields clients need.

Typical course response fields:

- `id`, `title`, `description`, `status`
- `price`, `capacity`
- `instructorId`
- `createdAt`

Typical user response fields:

- `id`, `fullName`, `email`, `username`
- `role`
- `createdAt`

Typical enrollment response fields:

- `id`, `enrolledAt`, `cancelledAt`
- `status`
- `userId`, `courseId`

## Enums and dates

Prefer enums stored as strings over raw integers.

Request/response enums should match the documented spelling exactly:

```text
DRAFT | PUBLISHED | ARCHIVED
ACTIVE | CANCELLED
```

Dates should use ISO-8601 strings.

## HTTP conventions

- `POST` create → `201 Created` + response body + optional `Location`
- `GET` → `200 OK`
- `PUT` full update → `200 OK`
- `PATCH` state transition → `200 OK`
- `DELETE` resource cancellation → `200 OK` or `204 No Content`
- missing resource → `404`
- validation error → `400`
- duplicate/conflict → `409`

## Pagination and sorting

Collection endpoints can expose:

- zero-based `page`
- `size`
- `sort=field,direction`

Be careful with:

- exposing raw `PageImpl` JSON if clients expect a stable shape
- unbounded page sizes
- arbitrary sort fields
- huge unpaginated lists

## Error contract

Use one error format. Spring `ProblemDetail` is a good default:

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

## Common pitfalls

- returning entities directly
- missing fields in response DTOs
- inconsistent enum spelling
- mismatched status codes
- leaking password or token hashes
- null-returning factory methods that hide mistakes
- changing response shape without versioning or documentation

## Related docs

- [Bean Validation](bean-validation.md)
- [Exception handling](exception-handling.md)
- [Course and enrollment rules](course-and-enrollment-rules.md)
- [Back to index](README.md)
