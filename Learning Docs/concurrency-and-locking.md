# Concurrency and Locking

## Core idea

A race condition happens when multiple requests read state, decide based on that state, and write before seeing each other's changes.

Database transactions alone do **not** prevent all races. Concurrency control needs:

- locks
- atomic updates
- unique constraints
- optimistic locking with retries
- or correct isolation levels

## Example: count-then-insert race

A capacity rule says:

```text
active enrollments must be <= course capacity
```

Unsafe implementation:

```java
if (countActive(courseId) >= capacity) throw ...;
insertEnrollment();
```

Two concurrent requests can both read count = 0, both pass the check, and both insert.

```text
A reads count 0
B reads count 0
A inserts
B inserts
capacity 1 violated
```

## Pessimistic locking

A database row lock serializes transactions that touch the same row:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select c from Course c where c.id = :id")
Optional<Course> findByIdForUpdate(@Param("id") Long id);
```

Flow:

```text
A begins tx, locks course row
B waits for lock
A checks capacity, inserts, commits
B acquires lock, sees A's enrollment, rejects
```

This protects:

- enrollment capacity checks
- duplicate enrollment checks for the same course
- course capacity updates
- archiving checks

Lock order matters to avoid deadlocks. Keep locked sections short.

## Unique constraints

Application checks are not enough for uniqueness:

```java
if (userRepository.existsByEmail(email)) throw ...;
userRepository.save(user);
```

Two concurrent registrations can both pass the check.

The database must enforce the invariant:

```sql
UNIQUE (email)
UNIQUE (username)
```

Then handle violations:

- normalize inputs where appropriate
- use `saveAndFlush()` when deterministic early constraint failure matters
- map `DataIntegrityViolationException` to `409 Conflict`

`saveAndFlush()` forces SQL execution immediately, but it still does not commit the transaction and flushes the whole persistence context.

## Optimistic locking

Instead of locking a row for the whole transaction, add a version column:

```java
@Version
private Long version;
```

On conflict, JPA throws an optimistic locking exception. The application can retry or return `409`.

In this project, entities carry `@Version` and `GlobalExceptionHandler` maps `OptimisticLockingFailureException` to `409 Conflict`.

Good when conflicts are rare and reads dominate.

## Isolation levels

Higher isolation can prevent anomalies but increases contention and retry complexity.

Understand:

- read committed
- repeatable read
- serializable

Do not rely on isolation alone for business invariants if a targeted lock or constraint is clearer.

## Distributed systems

In-memory locks work only within one JVM instance.

For multiple instances:

- database row locks
- Redis locks
- distributed coordination
- or atomic database updates

## How to verify concurrency fixes

Useful tests:

- parallel requests against a capacity-1 course
- parallel duplicate enrollments by one user
- parallel registration with same email/username
- assert one success and one conflict
- assert final row count

## Common pitfalls

- check-then-act without a lock or constraint
- relying on synchronized in a multi-instance deployment
- locking in different orders
- holding locks during external calls
- deleting/updating while another request reads stale data
- forgetting indexes on unique/filter columns
- using `saveAndFlush()` in bulk loops

## Related docs

- [Spring transactions](spring-transactions.md)
- [Course and enrollment rules](course-and-enrollment-rules.md)
- [Refresh token invalidation](refresh-token-invalidation.md)
- [Back to index](README.md)
