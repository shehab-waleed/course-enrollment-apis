# Spring Transactions

## Core idea

`@Transactional` wraps a method in one database transaction:

```text
open transaction
run method
commit on success
rollback on configured failures
```

## Why transactions matter

Transactions provide atomicity:

- multiple writes succeed together or fail together
- lazy-loaded data can be accessed while the persistence context is open
- dirty checking works on managed entities
- exceptions can trigger rollback

## Where to put `@Transactional`

Put it at the **service/use-case boundary**, not on controllers or Spring Data repository interfaces.

Good candidates:

- create/update/delete operations
- multi-step writes
- check-then-act use cases
- methods that load and map lazy associations

Read-only queries can use:

```java
@Transactional(readOnly = true)
```

## Managed entities and dirty checking

Inside a Spring transaction:

```java
Enrollment enrollment = enrollmentRepository.findById(id).orElseThrow();

enrollment.setStatus(EnrollmentStatus.CANCELLED);
enrollment.setCancelledAt(LocalDateTime.now());
```

Hibernate tracks the entity and updates the row at flush/commit. Explicit `save()` is unnecessary for managed entities.

New entities still need `save()`/`persist()`.

Outside a transaction, entities loaded by repository methods become detached; changing them does not persist automatically.

## Rollback rules

Default Spring rollback:

- `RuntimeException`
- `Error`

Default no rollback:

- checked exceptions

Therefore:

- domain exceptions should usually extend a runtime base exception
- or use `rollbackFor` explicitly

## Propagation

Default propagation is `REQUIRED`:

- joins an existing transaction if one exists
- otherwise creates a new transaction

Other modes (`REQUIRES_NEW`, `NESTED`, etc.) have specific use cases and complexity; use them deliberately.

## Self-invocation trap

Spring AOP uses a proxy around the bean.

```java
@Transactional
public void create() { ... }

public void createFromSameClass() {
    create(); // bypasses proxy if called internally
}
```

Calling a transactional method from inside the same class bypasses the transaction interceptor.

## Long transactions

Avoid holding a transaction open while doing:

- HTTP calls
- file I/O
- email sending
- slow CPU work

Keep transactions short and focused on database work.

## Special rollback cases

Sometimes a method must both persist a change and signal an error.

Example: detecting refresh-token reuse must revoke the token family and still return `401`.

```java
@Transactional(noRollbackFor = ResponseStatusException.class)
```

A nested outer transaction with default rollback rules can undo that intentional side effect. Be careful when wrapping methods that have custom rollback rules.

## Common pitfalls

- annotations on controllers or repositories instead of services
- self-invocation
- expecting checked exceptions to roll back by default
- relying on `readOnly = true` as security
- believing transactions prevent race conditions
- keeping transactions open across network calls
- ignoring `LazyInitializationException` after transaction ends

## Related docs

- [Concurrency and locking](concurrency-and-locking.md)
- [Lazy loading and N+1](jpa-lazy-loading-and-n-plus-one.md)
- [Exception handling](exception-handling.md)
- [Back to index](README.md)
