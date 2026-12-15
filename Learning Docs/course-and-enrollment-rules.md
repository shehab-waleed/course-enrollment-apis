# Course and Enrollment Rules

## Core idea

Business rules define valid states and transitions. They belong in domain objects and services, not controllers.

A useful question for every operation:

> What must be true before this operation is allowed, and what must remain true after it?

## Course lifecycle

A typical course lifecycle is:

```text
DRAFT -> PUBLISHED -> ARCHIVED
```

Rules:

- new courses start as `DRAFT`
- only admins manage lifecycle
- archived courses cannot return to editable or published state
- publishing requires valid required fields and business constraints

## Publishing rules

A publishable course should satisfy:

- title is non-blank
- price is non-null and `>= 0`
- capacity `>= 1`
- status is not already `PUBLISHED`
- status is not `ARCHIVED`

Price zero is a valid free course, not an error.

## Editing rules

Course updates should validate:

- course exists
- course is not archived
- title is valid
- price is valid and non-negative
- capacity is at least `1`
- new capacity cannot be lower than active enrollments
- referenced instructor exists

## Archiving rules

A course can be archived only when:

- it is not already archived
- it has no active enrollments

Archived courses reject new enrollments.

## Enrollment rules

### Eligibility

Only `PUBLISHED` courses accept enrollment.

Draft and archived courses are invalid enrollment targets.

### Duplicate enrollment

A user may have only one `ACTIVE` enrollment per course.

After cancellation, the user may enroll again.

### Capacity

Enrollment is rejected when active enrollment count reaches capacity.

Because capacity is a count-based invariant, it needs concurrency protection in addition to a simple check:

- row lock on course
- or atomic conditional update
- or database constraint/trigger

See [concurrency-and-locking.md](concurrency-and-locking.md).

### Ownership

Enrollment should use the authenticated user, not a client-provided user ID.

Cancellation should require ownership or an admin role.

### Soft delete

Cancelling enrollment is a state transition, not a hard delete:

```text
status: ACTIVE -> CANCELLED
cancelledAt: null -> timestamp
```

The seat is freed because capacity counts only active enrollments.

## State transitions and idempotency

State-changing operations should define:

- allowed source states
- target state
- rejected states
- whether repeating the operation is allowed

Example: cancelling an already-cancelled enrollment should either be rejected or return the current cancelled state consistently.

## Domain methods versus service logic

Good boundaries:

- entity answers simple state questions (`isPublishable`, `isEnrollable`)
- service coordinates repository queries, ownership, transactions, and use-case flow
- controller handles HTTP only

## Related docs

- [API contracts](api-contracts-and-dtos.md)
- [Concurrency and locking](concurrency-and-locking.md)
- [Spring transactions](spring-transactions.md)
- [Authorization and ownership](authorization-and-ownership.md)
- [Back to index](README.md)
