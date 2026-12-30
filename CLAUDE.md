# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

A small customer lookup app: a Java 17 / Spring Boot 3.5.6 multi-module Maven backend, PostgreSQL 17, and a React 19 + Vite 6 frontend. `AGENTS.md` (Spanish) explains the Maven reactor and packaging in more depth.

## IMPORTANT: Incremental delivery with approval

Build this application gradually. The user reviews and approves each result before work continues.

- Before building, state the next increment: what it includes, what it leaves out, and how to verify it. Wait for approval.
- One increment is one small slice the user can review on its own (for example, blank pages with their requests, or one service with its tests). Never build a whole layer or feature in one pass.
- Start from the base and add elements only when a current need asks for them. No speculative components, mocks, or dependencies.
- After building, report what changed and how to verify it, then stop. Do not start the next increment or commit without approval.
- These rules apply to delegated work too: include them in every brief to another agent or session, with the scope of the approved increment only.
- A pending or unanswered question is not approval.

## Commands

Run from the repository root.

```bash
# Database (PostgreSQL on 5432, Adminer UI on http://localhost:8081)
docker compose -f docker/compose.yaml up -d --wait

# Backend (port 8080; needs the database)
mvn clean verify
java -jar infrastructure/target/infrastructure-0.0.1-SNAPSHOT.jar

# Frontend (dev server on port 5173)
cd frontend && npm install && npm run dev     # npm run build / npm run preview also exist

# Stop the database (add -v to also delete the data volume)
docker compose -f docker/compose.yaml down
```

Backend connection settings can be overridden with `DB_URL`, `DB_USER` and `DB_PASSWORD`; the defaults match `docker/compose.yaml`.

Smoke test (`42` is seeded):

```bash
curl --fail http://localhost:8080/api/customers/42
curl --fail -X POST http://localhost:8080/api/customers \
  -H 'Content-Type: application/json' -d '{"id":"100","name":"Grace Hopper"}'
```

### Tests and lint

There are **no tests** (Java or JavaScript) and **no linter or formatter** configured. `mvn clean verify` only compiles and packages.

No module declares a test dependency. To add Java tests, first add `spring-boot-starter-test` with `<scope>test</scope>` to the module's POM (version comes from the Boot parent). Once tests exist, run a single one like this:

```bash
mvn test -pl application -am -Dtest='CustomerServiceTest#methodName' -Dsurefire.failIfNoSpecifiedTests=false
```

`-am` builds the upstream modules; the flag stops those modules from failing because they have no matching test. The class and method names above are placeholders.

## Architecture

Hexagonal layering across three Maven modules. Dependencies point inward: `infrastructure -> application -> domain`. All packages are under `com.example.demo.<module>`.

- `domain`: the `Customer(id, name)` record. No dependencies.
- `application`: `CustomerService` and the `CustomerRepository` port. No Spring dependency; keep it that way.
- `infrastructure`: Spring Boot entry point, REST controller, JDBC adapter, configuration and resources.

Wiring: `CustomerService` has no Spring annotations, so `CustomerServiceConfiguration` declares it as a `@Bean`, injecting the `CustomerRepository` implementation, which is the `@Repository` `PostgresCustomerRepository` (plain `JdbcTemplate` SQL, no JPA). Component scanning starts at `com.example.demo.infrastructure`, so a new use case in `application` also needs an explicit `@Bean` there.

Request flow: `frontend/src/App.jsx` calls `fetch("http://localhost:8080/api/customers/{id}")` directly -> `CustomerController` -> `CustomerService` -> `CustomerRepository` -> `PostgresCustomerRepository` -> `customer` table. The domain record is used as-is for JSON request and response bodies (no DTOs). The UI only does lookups; creation is API-only.

There is no Vite config and no dev proxy. Cross-origin access works only through `@CrossOrigin(origins = "http://localhost:5173")` on the controller, and the backend URL is hardcoded in `App.jsx`.

Schema: `spring.sql.init.mode=always` runs `infrastructure/src/main/resources/schema.sql` on every backend start. It creates the table if missing and seeds customer `42`. There is no migration tool.

## Gotchas

- **Build output and dependencies are committed to git**, and there is no root `.gitignore`: `*/target/`, `frontend/node_modules/` and `frontend/dist/` are tracked. `mvn clean/verify`, `npm install` and `npm run build` can dirty the working tree. Check `git status` and stage source files explicitly; never `git add -A`.
- The committed `node_modules` contains macOS arm64 binaries (esbuild, rollup), so it is not portable to other platforms.
- CORS allows exactly `http://localhost:5173`. Vite moves to another port if 5173 is busy, and `127.0.0.1` is a different origin; both break the UI's requests.
- Keep `import React` in every `.jsx` file. Without `@vitejs/plugin-react`, JSX compiles to `React.createElement`; removing the import still builds but fails in the browser.
- Editing `schema.sql` does not change an existing table (`CREATE TABLE IF NOT EXISTS`), and the database volume survives `down`. Use `down -v` to start over.
- `POST /api/customers` is an upsert: an existing `id` has its name overwritten and still returns `201`. There is no input validation; only database constraints apply.
- UI text is in Spanish.
