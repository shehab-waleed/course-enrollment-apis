# Authorization and Ownership

## Core idea

Authorization decides **what an authenticated caller is allowed to do**.

Two different checks are often needed:

- **Role check** — is the caller an admin or a student?
- **Ownership check** — is this resource owned by the caller?

Role checks alone are not enough. Two students have the same role, but one student should not cancel another student's enrollment.

## Authentication versus authorization

| Concern | Question | Typical HTTP status |
|---|---|---|
| Authentication | Who are you? | `401 Unauthorized` |
| Authorization | What may you do? | `403 Forbidden` |

## Role-based access control

Roles group capabilities:

```text
STUDENT -> enroll, cancel own enrollment, view own data
ADMIN   -> manage instructors, courses, users, and other users' enrollments
```

In Spring Security, authorities conventionally use the `ROLE_` prefix:

```java
new SimpleGrantedAuthority("ROLE_" + role.name())
```

Then method security can use:

```java
@PreAuthorize("hasRole('ADMIN')")
```

`@EnableMethodSecurity` must be enabled for `@PreAuthorize` to work.

## Method security locations

Typical rules:

- catalog write endpoints: admin only
- user listing and user administration: admin only
- self-access endpoints: admin or matching authenticated user
- student operations: student role
- cancellation: owner or admin

## Ownership checks

Never trust a client-supplied user ID when the authenticated principal can identify the user.

Unsafe pattern:

```http
POST /api/courses/10/enrollments
{"userId": 99}
```

The caller could enroll someone else.

Safer pattern:

- read the authenticated user from the security context
- enroll that user
- derive ownership from the authenticated principal

For cancellation or data viewing, compare the resource owner with the authenticated user unless the caller is an admin.

## Not-found versus forbidden

When a user tries to access another user's resource, there are two reasonable responses:

- `403 Forbidden` — you are not allowed
- `404 Not Found` — hide whether the resource exists

Hiding existence with `404` avoids leaking resource IDs and is common for user-owned resources.

## Security errors in filters versus controllers

Controller and service authorization failures can be handled by a global exception handler.

Security filter authorization and authentication failures occur before MVC and need:

- `AuthenticationEntryPoint` for unauthenticated requests
- `AccessDeniedHandler` for authenticated but forbidden requests

Without them, the security layer can return a different error format or status from the rest of the API.

## Identity modeling

If instructors need to log in, they must be linked to an authenticated identity. Common designs:

- add an `INSTRUCTOR` role to the user model
- link `Instructor` to `User`
- model instructors as users with a profile

A separate instructor table with no account cannot enforce instructor ownership.

## Common pitfalls

- checking only role and forgetting ownership
- trusting user IDs from request bodies
- locking down only controller methods and forgetting filter-level endpoints
- inconsistent `401`/`403` responses
- treating admin and self-access as the same rule
- no admin provisioning path

## Related docs

- [Authentication and JWT](authentication-and-jwt.md)
- [Exception handling](exception-handling.md)
- [Course and enrollment rules](course-and-enrollment-rules.md)
- [Back to index](README.md)
