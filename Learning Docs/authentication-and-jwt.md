# Authentication and JWT

## Core idea

Authentication proves **who the caller is**. It is separate from authorization, which controls **what the caller may do**.

A common stateless API pattern is:

- short-lived JWT access token
- long-lived refresh token stored in the database
- password hashing and a user lookup service

## Authorization header flow

1. Client logs in with username and password.
2. Server verifies credentials and returns an access token and refresh token.
3. Client sends the access token on protected requests:

```http
Authorization: Bearer <access-token>
```

4. A security filter validates the token and populates the security context.
5. The request continues to the controller if the token is valid.

## JWT properties

A JWT usually contains:

- subject: user identifier or username
- issued-at timestamp
- expiration timestamp
- signature

A typical Spring Security filter:

1. reads the `Authorization` header
2. checks the `Bearer ` prefix
3. extracts the username
4. loads the user
5. validates signature, subject, and expiry
6. sets `SecurityContextHolder`

## Password storage

Passwords must be hashed with a slow adaptive algorithm such as BCrypt.

Rules:

- never store raw passwords
- never return passwords in DTOs
- never log passwords
- enforce minimum/maximum password length
- BCrypt truncates input beyond its limit, so cap password length

## Refresh tokens

Access tokens are stateless and short-lived. Refresh tokens allow a client to get a new access token without storing the password.

Best practices:

- use a random opaque string, not a JWT
- store only a hash in the database
- rotate on use
- detect reuse
- revoke the token family when reuse is detected
- expire refresh tokens
- clean up expired and old revoked tokens

See [refresh-token-invalidation.md](refresh-token-invalidation.md).

## Filter error handling

Security filters run before Spring MVC. That has an important consequence:

- `@RestControllerAdvice` handles controller/service exceptions
- filter-level authentication errors need their own response handling

A filter can catch invalid token errors and return `401`, or it can delegate to an `AuthenticationEntryPoint`. For a consistent API, all authentication failures should use one response format.

## Common pitfalls

- storing secrets or tokens in plaintext
- using long-lived access tokens
- skipping refresh-token rotation
- trusting a `userId` from the request body for "who am I"
- forgetting to skip JWT parsing on public auth endpoints
- confusing authentication (`401`) with authorization (`403`)
- no rate limiting or account lockout on auth endpoints

## Related docs

- [Refresh token invalidation](refresh-token-invalidation.md)
- [Authorization and ownership](authorization-and-ownership.md)
- [Configuration and profiles](configuration-and-profiles.md)
- [Back to index](README.md)
