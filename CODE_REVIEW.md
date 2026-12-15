# Findings

Last reviewed: 2026-12-15. Remaining items are design, security, concurrency, configuration, and operational work. Items are ranked by priority within each severity.

## High

None.

## Skipped

- **Security errors not normalized** — skipped for now. `config/SecurityConfig.java:25-40`.

## Medium

1. **JWT secret rotation missing** — single key, no `kid`/rotation overlap. `services/JwtService.java`.
2. **No auth rate limiting/lockout** — public auth endpoints unthrottled. `config/SecurityConfig.java:31`.
3. **No global session revocation** — no logout-all or password-change revocation. `services/RefreshTokenService.java:57-62`.
4. **Instructor/User identity split** — `Instructor` not a `User`; no instructor role/link. `entities/Instructor.java`, `entities/User.java`, `enums/Role.java`.
5. **Actuator exposure** — authenticated only, no role/exposure policy. `pom.xml`, `config/SecurityConfig.java`.
6. **CORS hardcoded** — only `http://localhost:3000`. `config/CorsConfig.java:11-13`.
7. **Unrequested duplicate-course rule** — titles unique per instructor. `services/CourseService.java:48-55`.
8. **Title search fragile** — collation-dependent, redundant cast, unescaped wildcards. `repositories/specifications/CourseSpecification.java:17-21`.
9. **No page-size/sort limits** — arbitrary size/sort. `controllers/*`, `application.yml`.
10. **Unbounded lists** — user/course enrollments and instructor courses. `services/EnrollmentService.java:74-95`, `services/CourseService.java:75-84`.
11. **Raw `Page` serialization** — unstable Spring Data JSON. `controllers/CourseController.java:24-33`, `controllers/InstructorController.java:26-33`, `controllers/UserController.java:24-30`.
12. **One exception for multiple rules** — `CourseCannotBeEnrolled` covers duplicate and state failures. `services/EnrollmentService.java`.
13. **Anemic entities** — setters plus service-side state mutation. `entities/*`, `services/*`.
14. **Timing issues** — wall clock, boxed values, failures skipped. `aspects/RequestDurationLoggerAspect.java:19-27`.
15. **Log levels wrong** — failures and every request at INFO. `aspects/EndpointCallLoggingAspect.java:23-47`.

## Low

1. **Docker build skips tests** — `-DskipTests`. `Dockerfile:13`.
2. **Compose app has no healthcheck** — only MySQL checked. `docker-compose.yml:14-35`.
3. **Repeated token parsing** — validates by parsing multiple times. `services/JwtService.java:69-81`.
