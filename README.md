## Learning notes

This needs **JDK 25** to build (the generated Micronaut 5.x dependencies are compiled for it).
An older JDK is fine for *running* your own code, but Gradle itself and these libraries require 25+.
If `java -version` isn't already 25, point Gradle at one explicitly (already set for you in
`gradle.properties` via `org.gradle.java.home` — override it there if your JDK 25 lives elsewhere).

```bash
docker compose up -d           # starts Postgres on localhost:5433 (see docker-compose.yml)
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
./gradlew run                  # starts the server on http://localhost:8080, runs Flyway automatically
./gradlew test                 # runs everything in src/test, against the same real Postgres
```

There's no separate test database — tests hit the same Postgres container as `./gradlew run`.
That's a deliberate simplification for a learning project; a real app would isolate test data with
something like Testcontainers instead of sharing one database between dev and test.

### What's here, in order of complexity

1. **`HelloController`** (`/hello`, `/hello/{name}`) — the smallest possible controller: routes
   are just annotated methods (`@Get`, `@PathVariable`), resolved at *compile time* via annotation
   processing rather than runtime reflection/classpath scanning. Marked `@Secured(IS_ANONYMOUS)` so
   it stays open even with security enabled — contrast with `TaskController` below.

2. **`tasks/Task.java`** and **`tasks/NewTaskRequest.java`** — plain Java records marked
   `@Serdeable` (JSON) *and* `@MappedEntity`/`@Id` (Micronaut Data) — the two concerns are
   independent annotations on the same type. `NewTaskRequest` also shows Bean Validation
   (`@NotBlank`) — invalid request bodies get rejected with a 400 automatically.

3. **`tasks/TaskRepository.java`** — a Micronaut Data JDBC repository. It's just an interface;
   Micronaut generates the SQL from the method name (`findByUserId` → `WHERE user_id = ?`) at
   *compile time*. A typo in a property name is a compile error, not a runtime surprise.

4. **`tasks/TaskController.java`** (`/tasks`) — CRUD (`GET`/`POST`/`DELETE`), `@Secured(IS_AUTHENTICATED)`
   at the class level so every route needs a valid JWT. Each method takes an `Authentication`
   parameter and resolves it to a user id, scoping every query so users can only ever see or modify
   their own tasks — asking for someone else's task by id returns 404, not 403 (doesn't even confirm
   it exists).

5. **`users/` package** — `AppUser` (Micronaut Data entity), `PasswordHasher` (PBKDF2 via the JDK's
   own `javax.crypto` — Micronaut Security's built-in `PasswordEncoder` bean doesn't exist in this
   version, so this hashes passwords directly instead), `RegisterController` (`POST /register`,
   `@Secured(IS_ANONYMOUS)` — signup is app-specific, Micronaut doesn't provide it), and
   `UserPasswordAuthenticationProvider`, which is what actually backs the **built-in `POST /login`**
   endpoint (`micronaut-security-jwt` gives you that route for free once an
   `AuthenticationProvider` bean exists — there's no `LoginController` in this codebase).

6. **Flyway migration** (`db/migration/V1__create_users_and_tasks.sql`) — runs automatically on
   startup (see the `flyway:` block in `application.yml`); `tasks.user_id` has a foreign key to
   `users.id` with `ON DELETE CASCADE`.

7. **Tests** (`src/test/java`) — `@MicronautTest` boots a *real* embedded server per test class
   against the *real* Postgres container; `@Client("/")` makes real HTTP calls, not mocks.
   `TaskControllerTest.eachUserOnlySeesTheirOwnTasks` registers two users and proves isolation
   end-to-end — the single most important test in this project.

### Trying it by hand

```bash
curl -X POST localhost:8080/register -H 'Content-Type: application/json' \
  -d '{"email":"you@example.com","password":"correct horse battery staple"}'

TOKEN=$(curl -s -X POST localhost:8080/login -H 'Content-Type: application/json' \
  -d '{"username":"you@example.com","password":"correct horse battery staple"}' \
  | python3 -c "import json,sys; print(json.load(sys.stdin)['access_token'])")

curl -X POST localhost:8080/tasks -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"title":"Learn Micronaut security"}'

curl localhost:8080/tasks -H "Authorization: Bearer $TOKEN"
```

### Before this touches anything beyond your laptop

- **`gradle.properties`**'s `org.gradle.java.home` and the Postgres password in `docker-compose.yml`
  are fine for local dev, never for a real deployment.
- **Set `JWT_GENERATOR_SIGNATURE_SECRET`** to a real random secret via env var — `application.yml`
  falls back to a hardcoded placeholder if it's unset, which is only safe because nothing depends
  on it outside your machine right now.
- The management endpoints (`/health`, `/info`, `/metrics`, `/loggers`) are `sensitive: false` —
  open to anyone who can reach the port. Fine on `localhost`, not fine on the internet.

### Things to try next

- Add a `refresh_token`-based re-authentication flow (Micronaut Security already issues one; nothing
  currently consumes it).
- Add a `roles` column to `users` and an `@Secured("ADMIN")` endpoint to see role-based access control.
- Swap the hand-rolled `PasswordHasher` for a real Micronaut Security password-encoding module if/when
  one exists for this Micronaut version — check the release notes for `micronaut-security`.

---

## Micronaut 5.1.0 Documentation

- [User Guide](https://docs.micronaut.io/5.1.0/guide/index.html)
- [API Reference](https://docs.micronaut.io/5.1.0/api/index.html)
- [Configuration Reference](https://docs.micronaut.io/5.1.0/guide/configurationreference.html)
- [Micronaut Guides](https://guides.micronaut.io/index.html)
---

- [Micronaut Gradle Plugin documentation](https://micronaut-projects.github.io/micronaut-gradle-plugin/latest/)
- [GraalVM Gradle Plugin documentation](https://graalvm.github.io/native-build-tools/latest/gradle-plugin.html)
- [Shadow Gradle Plugin](https://gradleup.com/shadow/)
## Feature micronaut-aot documentation


- [Micronaut AOT documentation](https://micronaut-projects.github.io/micronaut-aot/latest/guide/)


## Feature serialization-jackson documentation


- [Micronaut Serialization Jackson Core documentation](https://micronaut-projects.github.io/micronaut-serialization/latest/guide/)


