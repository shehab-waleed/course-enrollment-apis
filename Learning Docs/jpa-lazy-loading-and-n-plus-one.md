# Lazy Loading and N+1

## Core idea

JPA associations have fetch types:

- `LAZY` — load related data only when accessed
- `EAGER` — load related data whenever the owning entity is loaded

Lazy loading is usually the right default. Eager loading everywhere causes unnecessary queries.

## N+1 problem

Loading `N` parent rows and then touching a lazy association for each parent creates:

```text
1 query for parents
+ N queries for children/related rows
```

Example:

```java
List<Course> courses = courseRepository.findAll();
courses.forEach(course -> course.getInstructor().getFullName());
```

If `instructor` is lazy, Hibernate runs one instructor query per course.

## Lazy loading and transactions

A lazy proxy needs an open persistence context.

```java
@Transactional(readOnly = true)
public List<CourseDetails> findAll() {
    List<Course> courses = courseRepository.findAll();
    return courses.stream().map(CourseDetails::of).toList();
}
```

Without a transaction around mapping, the entity may be detached and accessing a lazy field throws `LazyInitializationException`.

## Open Session In View

OSIV keeps the persistence context open for the whole HTTP request.

Pros:

- lazy loading accidentally works in DTO mapping

Cons:

- hides N+1 problems
- keeps database resources open longer
- blurs transaction boundaries
- can cause surprising queries during serialization

Best practice: disable OSIV and fetch explicitly.

```yaml
spring:
  jpa:
    open-in-view: false
```

## Entity graphs

`@EntityGraph` is a per-query fetch plan.

```java
@EntityGraph(attributePaths = "instructor")
Optional<Course> findById(Long id);
```

It tells JPA to fetch the association with the parent query.

Benefits:

- targeted to specific repository methods
- keeps default mapping lazy
- avoids N+1 for queries that need the association

`FetchType.EAGER` is coarse; `@EntityGraph` is query-specific.

## Join fetch

JPQL alternative:

```java
@Query("select c from Course c join fetch c.instructor where c.id = :id")
Optional<Course> findByIdWithInstructor(Long id);
```

Entity graphs and join fetch solve the same problem; do not combine them blindly.

## Pagination with collections

Fetching a one-to-many collection with pagination can cause Hibernate to fetch all rows and paginate in memory.

Safer options:

- DTO projection
- two-query approach
- `Set` instead of `List`
- explicit count query
- avoid collection fetch with pagination

Many-to-one associations are generally safe with entity graphs and pagination.

## DTO projection

For read-heavy endpoints, select only needed columns:

```java
@Query("""
    select new com.example.CourseSummary(
        c.id, c.title, i.id, i.fullName
    )
    from Course c join c.instructor i
    """)
List<CourseSummary> findCourseSummaries();
```

Benefits:

- fewer columns
- no entity graph overhead
- no lazy-loading traps

## How to verify

- enable SQL logging in development
- count queries for a list endpoint
- check Hibernate statistics
- test endpoints with OSIV disabled
- watch for repeated identical selects

## Related docs

- [Spring transactions](spring-transactions.md)
- [Configuration and profiles](configuration-and-profiles.md)
- [Integration testing](integration-testing.md)
- [Back to index](README.md)
