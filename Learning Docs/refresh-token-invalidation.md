# Refresh Token Invalidation & Locking

## Core Idea

A JWT alone **cannot be revoked** before it expires because it is stateless. So we separate two token types:

- **Access Token**: a short-lived JWT, configurable through `app.jwt.access-token-ttl` (default 15 minutes), validated without a database lookup.
- **Refresh Token**: a long-lived random token, configurable through `app.jwt.refresh-token-ttl` (default 7 days), stored in the database as a hash, and revoked when needed.

The refresh token is not a JWT. It is a random string, and we store only its SHA-256 hash. That way, if the database leaks, the tokens themselves cannot be used.

---

## Tables and Fields

```text
refresh_tokens
├── id
├── token_hash        (unique, SHA-256)
├── user_id
├── family_id         (UUID per login session)
├── created_at
├── expires_at
├── revoked_at
└── replaced_by_id
```

### What does familyId mean?

`familyId` groups all refresh tokens that came from **the same login session**.

Example:

```text
Login 1 → family F1
  refresh → T1 revoked, T2 issued
  refresh → T2 revoked, T3 issued

Login 2 (another device) → family F2
  refresh → T4 revoked, T5 issued
```

- `F1` and `F2` are separate sessions.
- `T1 → T2 → T3` is the rotation chain inside the same session.
- `T3` and `T5` are the currently valid tokens.

`familyId` is internal only; it is never sent to the client.

---

## Flows

### Login

1. Create an access JWT (15 minutes).
2. Create a random refresh token.
3. Store its hash + a new `family_id` + `expires_at`.
4. Return both tokens to the client.

### Refresh

`POST /api/auth/refresh`

```json
{
  "refreshToken": "..."
}
```

1. Hash the incoming token.
2. Look it up in the database.
3. If missing or expired → `401`.
4. If `revoked_at != null` → the token was already used:
   - Treat it as reuse / theft.
   - Revoke every token in the same `family_id`.
   - Return `401`.
5. Otherwise, inside the same transaction:
   - Mark the old token `revoked_at = now`.
   - Set `replaced_by_id` to the new token.
   - Create a new refresh token in the same family.
   - Issue a new access JWT.

### Logout

`POST /api/auth/logout`

```json
{
  "refreshToken": "..."
}
```

- Revokes the submitted token.
- Returns `204`.
- The old access token stays valid until it expires (15 minutes), which is acceptable with its short lifetime.

---

## Reuse Detection

Scenario:

1. The client holds `T2` (the current token).
2. Someone steals `T1` (an old token that was already rotated).
3. The attacker calls refresh with `T1`.
4. The server sees `T1` is revoked → assumes the chain was leaked.
5. It revokes the entire family `F1`.
6. The legitimate client's `T3` also becomes invalid, and both parties must log in again.

Without `familyId`, we would only reject `T1` and would not be able to stop the rest of the chain.

---

## Locking Used

### Pessimistic Write Lock

In `RefreshTokenRepository`:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select refreshToken from RefreshToken refreshToken where refreshToken.tokenHash = :tokenHash")
Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);
```

This translates roughly to:

```sql
SELECT * FROM refresh_tokens WHERE token_hash = ? FOR UPDATE;
```

The first request locks the token row. Any other request on the same row **waits** until the first transaction finishes.

### Why do we need it?

If two refresh requests arrive with the same token at the same moment:

1. Request A locks the row.
2. Request B waits.
3. A marks the token revoked, creates a new token, and commits.
4. B proceeds, finds the token revoked, treats it as reuse, revokes the family, and returns `401`.

Without the lock, both requests could pass and issue two valid tokens from the same token, which breaks rotation.

### noRollbackFor

```java
@Transactional(noRollbackFor = ResponseStatusException.class)
```

When we detect reuse, call `revokeFamily`, and then throw a `ResponseStatusException` with `401`, the exception **must not** roll back the revocation.

Without it, the family revocation would be reverted while a `401` is returned even though the tokens are still usable.

### Note

The lock is on the token row itself, not on the whole family. If you need a stronger guarantee for every token in the same session, you can add a `sessions` or `token_families` table and lock the session row.

---

## Locking Alternatives

### 1. Optimistic Locking

Add `@Version` to `RefreshToken`:

```java
@Version
private Long version;
```

The first transaction succeeds. The second gets `OptimisticLockingFailureException`, so it must either retry or reject the request as reuse.

**Pros:**
- No long DB locks.

**Cons:**
- Requires retry and exception handling.
- Conflicts are expected when the client refreshes twice in a row.

### 2. Atomic Conditional Update

Instead of `SELECT ... FOR UPDATE`, perform a conditional update and check how many rows changed:

```java
@Modifying
@Query("""
    update RefreshToken refreshToken
    set refreshToken.revokedAt = :now
    where refreshToken.tokenHash = :tokenHash
      and refreshToken.revokedAt is null
      and refreshToken.expiresAt > :now
    """)
int claimToken(@Param("tokenHash") String tokenHash, @Param("now") LocalDateTime now);
```

- Result `1` → this request won the right to rotate.
- Result `0` → the token is missing, expired, or already used.

**Pros:**
- Faster.
- No extended lock.
- Better scalability.

**Cons:**
- More logic.
- Needs extra queries for reuse detection and to load the user and family.

### 3. Unique Constraint + Delete/Insert

Keep `token_hash` unique and try to delete the old token or insert the new one atomically.

**Better suited if** tokens are deleted instead of marked revoked. But we need to keep revoked tokens for reuse detection, so this approach is not sufficient on its own.

### 4. Distributed Lock with Redis

If you have more than one instance and need a lock at the family or user level:

- Redisson
- Redis `SET NX`

**Pros:**
- Does not put load on database locks.

**Cons:**
- Extra infrastructure.
- Must handle lock expiry and failure cases.

### 5. synchronized / ReentrantLock

**Not suitable** unless you have a single instance.

With multiple instances, each one has its own independent lock, and the race remains.

### 6. Serializable Isolation

```java
@Transactional(isolation = Isolation.SERIALIZABLE)
```

**Not recommended** here. It is heavy, causes retries, and behaves differently depending on the database.

---

## Quick Comparison

| Approach | Lock | Complexity | Best For |
|---|---|---|---|
| Pessimistic Write | DB row lock | Simple | Low-to-moderate traffic |
| Optimistic | @Version | Medium | Few conflicts |
| Atomic Update | No extended lock | Medium | High traffic |
| Redis Lock | External | High | Multi-instance / distributed |
| synchronized | JVM only | Simple | Single instance |
| Serializable | DB isolation | High | Very rare cases |

---

## Recommendation

- **Simple systems:** Pessimistic Write Lock is easy to reason about and correct.
- **Higher traffic:** consider atomic conditional updates.
- **Distributed systems:** use a Redis lock or a session-level table lock.

---

## Scheduled Cleanup

Refresh tokens accumulate over time. A cleanup process should remove:

- tokens whose `expiresAt` is in the past
- revoked tokens older than a retention window

Important rules:

- Keep revoked tokens long enough for reuse detection to identify stolen tokens and revoke the family.
- Do not delete active, unexpired tokens.
- Index `expires_at` and `revoked_at` for cleanup queries.
- Run cleanup in a transaction.
- In multi-instance deployments, use a lock/scheduler coordination mechanism or a dedicated worker so cleanup is not duplicated unnecessarily.
- Keep retention configurable.

Example cleanup predicate:

```text
expiresAt < now
OR (revokedAt != null AND revokedAt < now - revokedRetention)
```

---

## Design Trade-offs and Extensions

- Access token lifetime should be short because it cannot be revoked without extra state.
- Refresh token lifetime should be long enough for usability but bounded.
- Logout of one refresh token does not revoke other sessions.
- Access tokens remain valid until expiry unless a denylist or token-version mechanism exists.
- Common extensions:
  - logout from all devices
  - revoke all tokens on password change
  - key rotation with `kid`
  - reuse-detection metrics and alerts
  - cleanup scheduling and monitoring

---

## Related Files

- `entities/RefreshToken.java`
- `repositories/RefreshTokenRepository.java`
- `services/RefreshTokenService.java`
- `services/AuthService.java`
- `controllers/AuthController.java`
- `config/JwtProperties.java`
- `config/RefreshTokenCleanupProperties.java`
- `jobs/RefreshTokenCleanupJob.java`
- `services/JwtService.java`
- `src/main/resources/application.yml`

---

## Related Docs

- [Authentication and JWT](authentication-and-jwt.md)
- [Spring transactions](spring-transactions.md)
- [Configuration and profiles](configuration-and-profiles.md)
- [Integration testing](integration-testing.md)
- [Back to index](README.md)
