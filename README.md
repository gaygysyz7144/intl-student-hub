# Intl Student Hub

Life assistance and sharing platform for new international students in China
(Course project: Team Standards Project Practicum, Topic 2).

## What it does
- Publish and search posts: shared rentals, second-hand items, events and travel, help requests, language partners
- Private messages and post favorites
- Lightweight intelligent module: tag-based recommendation, keyword matching of help requests to senior students, detection of outdated posts
- Reports and moderation: users report posts, an admin removes a post or dismisses the report

## Tech stack
| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.0.8, MyBatis, MySQL |
| Frontend | Vue 3, Axios |
| Auth | BCrypt (spring-security-crypto), JWT (jjwt) + HandlerInterceptor |
| Tools | Git/GitHub, Maven, IntelliJ IDEA |

## Repository layout
```
backend/    Spring Boot application
frontend/   Vue application
database/   schema.sql (tables + seed tags)
docs/       standards, requirements, tests, AI usage log, meetings, weekly reports
.github/    pull request template
```

## How to run (fill in as the project grows)
1. Create the database: `mysql -u root -p < database/schema.sql` (an existing database only needs the files in `database/migrations/`, run once)
2. Copy `backend/src/main/resources/application-local.yaml.example` to `application-local.yaml` and set your own password (this file is git-ignored).
3. Backend: open `backend` in IntelliJ IDEA and run `IntlhubApplication` (there is no Maven wrapper in this project)
4. Frontend: `cd frontend && npm install && npm run dev`

## Tests
- **Unit tests** (JUnit 5 + Mockito, no database needed): in IntelliJ right-click `backend/src/test/java` and run all tests.
- **API checks with the real database:** start `IntlhubApplication` (not the test run configuration), then in a terminal
  `read -s MYSQL_PWD; export MYSQL_PWD` (type your MySQL password) and `bash scripts/smoke-test.sh`.
  The script prints PASS or FAIL for each check. It creates fake users (`anna_senior`, `ali_help`, `admin_test`, password `TestPass123`),
  makes `admin_test` an admin and writes test posts into the local database, so never run it against a shared or real database.
- Test cases and results: `docs/03-test-plan.md`.

## Admin and senior students
- The first admin is made in the database on purpose: `UPDATE user SET role = 'ADMIN' WHERE username = '...';` and log in again afterwards, because the role is part of the token.
- An admin can mark a user as senior student with `PUT /api/admin/users/{id}/senior` and body `{"isSenior": true}`. Senior students whose interest tags fit a help request are suggested to its author.
- Reported posts are handled on the Admin page of the frontend (menu entry "Admin", only for admins).
- An existing database needs the files in `database/migrations/` once (they are listed by date).

## API overview
All endpoints, their rules and error codes are listed in `docs/02-requirements-design.md`.

## AI usage
See `docs/ai-usage-convention.md` and `docs/04-ai-usage-log.md`. AI-generated code is marked with `// AI-assisted`.
