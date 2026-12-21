# Grade Management System

Distributed web application for managing students, subjects and grades.
University project for **TPJAD** (Java Technologies for Distributed
Applications), team G4, three members.

A teacher opens one web page and can keep the whole record of a semester: who
is enrolled, what they study, what marks they received, and how everybody is
doing. A student opens the same application and sees only their own record.

---

## Features

**Students**
- add, edit and delete students
- search by first or last name, filter by year of study
- a detail page per student with all their marks, their average and the credits
  they earned

**Subjects**
- add, edit and delete subjects, each with a code, a teacher, credits and a
  semester
- search by name, filter by semester

**Grades**
- award a mark from 1 to 10 to a student for a subject, with the exam date and
  an optional note
- one mark per student and subject, so an average always means something
- filter the list by student or by subject
- failing marks are shown in red everywhere

**Reports**
- simple and credit-weighted averages, credits earned and personal position
- ranking of students and an overview of the class for teachers
- statistics per subject: average, highest, lowest, pass rate
- a histogram of the grade distribution and a chart of the ranking

**Accounts**
- sign in, refresh the page without losing the session, and log out
- a **teacher** manages academic records, sees all reports and can create
  accounts through the API
- a **student** sees their own record, graded subjects, marks and personal
  report in the browser, with nothing to add, edit or delete

**Access today.** The auth and reports services enforce permissions on the
server. The gateway still forwards academic requests without checking tokens.
Direct calls to the students, subjects and grades APIs remain open until part 3.
Use the demo on a trusted local machine.

**Everywhere**
- the data is validated twice, in the browser and on the server
- every error comes back as a readable message, not a stack trace
- the whole API is documented and testable in Swagger UI

---

## Architecture

```
                     ┌──────────────────────────┐
                     │     React front end      │
                     │      localhost:3000      │
                     └─────────────┬────────────┘
                                   │ /api/**  (HTTP)
                     ┌─────────────▼────────────┐
                     │        api-gateway       │  single entry point
                     │      localhost:8080      │  routes API requests
                     └──┬────────┬────────┬─────┘
        /api/students   │        │        │   /api/auth/**
        /api/subjects   │        │        └──────────────────┐
        /api/grades     │        │ /api/reports/**           │
          ┌─────────────▼──┐  ┌──▼───────────────┐  ┌────────▼───────┐
          │ grades-service │◄─┤  reports-service ├─►│  auth-service  │
          │ localhost:8081 │  │  localhost:8082  │  │ localhost:8083 │
          │  owns the data │  │   no database    │  │ accounts, roles│
          └────────┬───────┘  └──────────────────┘  └────────┬───────┘
                   │ JDBC                                    │ JDBC
          ┌────────▼───────┐                        ┌────────▼───────┐
          │    gradesdb    │                        │     authdb     │
          └────────┬───────┘                        └────────┬───────┘
                   └──────────────┬──────────────────────────┘
                        ┌─────────▼──────────┐
                        │     PostgreSQL     │
                        │   localhost:5432   │
                        └────────────────────┘
```

1. The browser sends API calls through nginx or Vite to the **gateway**.
2. **grades-service** owns the students, subjects and grades in `gradesdb`.
3. **reports-service has no database**. It checks the current user with
   auth-service and asks grades-service for the marks over HTTP.
4. **auth-service** manages accounts and revoked tokens in `authdb`. It checks
   the student id with grades-service when a teacher creates a student account.

### Technologies

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 |
| Persistence | Spring Data JPA over Hibernate, Flyway migrations |
| Database | PostgreSQL 16 |
| Gateway | Spring Cloud Gateway |
| Service to service | HTTP, Spring `RestClient` |
| Accounts | Spring Security Crypto (BCrypt), JJWT (HS256) |
| Front end | React 19, React Router 7, Vite, Recharts |
| API documentation | springdoc OpenAPI 3, Swagger UI |
| Tests | JUnit 5, Mockito, MockMvc, H2, Playwright |
| Packaging | Docker, docker compose, nginx |

### Data model

```
students                 grades                      subjects
────────                 ──────                      ────────
id            ┐          id                     ┌─   id
first_name    │          student_id  ───────────┘    code (unique)
last_name     └────────  subject_id  ───────────┐    name
email (unique)           grade_value  1..10     └─   teacher
registration_number      exam_date                   credits
study_year               observations                semester
                         UNIQUE(student_id, subject_id)
```

Deleting a student or a subject deletes the attached grades, both through the
JPA cascade and through `ON DELETE CASCADE` in the schema.

The separate `authdb` holds `users` and `revoked_tokens`. A student account
references the academic record by id. Deleting the academic record leaves
the account in place and requests for that record return 404.

---

## How to run it

### Everything at once, with Docker

```bash
docker compose up --build
```

| What | Address |
|---|---|
| Application | http://localhost:3000 |
| Gateway | http://localhost:8080 |
| Swagger, grades | http://localhost:8081/swagger-ui.html |
| Swagger, reports | http://localhost:8082/swagger-ui.html |
| Swagger, auth | http://localhost:8083/swagger-ui.html |
| PostgreSQL | `localhost:5432`, databases `gradesdb` and `authdb`, user `grades`, password `grades` |

Open the application and sign in with one of the local demo accounts below.
Flyway loads the academic records with `V2__seed_demo_data.sql` and the accounts
with `V1__create_users.sql`. Stop the stack with `docker compose down` to keep
the data in the named volume.

| Username | Password | Role | Name | Student id |
|---|---|---|---|---|
| `teacher` | `Teacher123` | TEACHER | Ioan Badarinza | — |
| `catalina` | `Student123` | STUDENT | Catalina Ungurean | 1 |
| `andrei` | `Student123` | STUDENT | Andrei Popescu | 2 |
| `maria` | `Student123` | STUDENT | Maria Ionescu | 3 |
| `radu` | `Student123` | STUDENT | Radu Dumitru | 4 |
| `elena` | `Student123` | STUDENT | Elena Marin | 5 |

PostgreSQL runs the database creation script only on the first start of a
volume. If an older volume has only `gradesdb`, keep it and run these commands
once before starting the whole stack.

```bash
docker compose up -d --wait postgres
docker compose exec postgres psql -U grades -d gradesdb -c "CREATE DATABASE authdb OWNER grades"
```

**If the gateway or front end port is taken**, copy `.env.example` to `.env`
and change `GATEWAY_PORT` or `FRONTEND_PORT`. On Catalina's machine Jenkins
holds 8080, so her `.env` says `GATEWAY_PORT=8090`. Inside Docker the gateway
still listens on 8080. For `npm run dev`, set the matching `VITE_API_TARGET`
in `frontend/.env`, for example `VITE_API_TARGET=http://localhost:8090`.

### From the IDE, for development

```bash
docker compose up -d postgres          # only the database
```

Start `GradesServiceApplication`, `AuthServiceApplication`,
`ReportsServiceApplication` and `ApiGatewayApplication`. Run the following
commands from the project root to start the front end.

```bash
cd frontend
npm ci
npm run dev                            # http://localhost:5173
```

### Build and test

The Maven wrapper is committed, so **Maven does not need to be installed** —
only JDK 21 and Node 22.

```bash
./mvnw clean verify        # Linux, macOS, Git Bash
.\mvnw.cmd clean verify    # Windows PowerShell

cd frontend
npm ci
npm run build
npx playwright install chromium
npm test
```

The browser tests start Vite and mock the API. To use an installed Chrome
instead of downloading Chromium, set `$env:PLAYWRIGHT_CHANNEL='chrome'` in
PowerShell before `npm test`. For a quick check with Docker running, run
`bash scripts/smoke-test.sh` from the root. Set `GATEWAY` to the full gateway
URL if you changed its port.

---

## The three parts

The project is split into three parts, one per team member. Each person writes
the tests for their own code.

### Part 1 — Catalina — **DONE**

The project structure and the first service end to end.
`docker compose up --build` already brings the whole system up.

**Repository and build**
- Maven parent with the four modules, committed Maven wrapper, `.gitignore`,
  `.gitattributes`, GitHub Actions building both halves on every push.

**grades-service, complete** — the module that owns the academic database
- `Student`, `Subject` and `Grade` entities mapped with JPA and Hibernate.
- Three Spring Data repositories, with `join fetch` queries so a page of grades
  costs one query instead of one per row.
- Business rules: unique e-mail, unique registration number, unique subject
  code, one grade per student and subject.
- REST controllers for students, subjects and grades.
- Request and response records validated with Bean Validation.
- A global exception handler returning 400, 404 and 409 in one JSON shape.
- Flyway migrations for the schema and the demo data.
- Swagger UI.

**React front end** — the shell and the screens for this service
- Vite setup, routing, layout, shared HTTP client.
- Reusable components: `Modal`, `ConfirmDialog`, `Field`, `StatusMessage`,
  `EmptyState`, `Avatar`, `StatCard`, `GradeBadge`, and the `useAsyncList` hook.
- Students list with search, year filter and stat cards; student detail page;
  subjects list with search and semester filter; grades list with filters; and
  the create, edit and delete forms for all three.
- One stylesheet of design tokens reused by the login and report screens.

**The database**
- PostgreSQL 16, running as its own container, with the data kept in the named
  volume `postgres-data`, so it survives `docker compose down`.
- The schema is created by the Flyway migration `V1__create_schema.sql`, not by
  Hibernate: `ddl-auto: validate` means Hibernate refuses to start if the tables
  and the entities disagree, which catches a bad mapping immediately.
- `V2__seed_demo_data.sql` loads five students, five subjects and ten grades, so
  the application is never shown empty.
- The connection is configured once, in
  `grades-service/src/main/resources/application.yml`, and overridden in
  `docker-compose.yml` with `SPRING_DATASOURCE_URL`, where the host is the name
  of the database container rather than localhost.
- Only grades-service connects to `gradesdb`. reports-service reads the data
  over HTTP.

**Prepared for both roles**
- `src/auth/AuthContext.jsx` is the only place the front end learns who is using
  it. It hands every page a role and, for a student, their id.
- Every page already obeys that role: a student gets their own record as their
  home page, only the subjects they have a grade in, only their own marks, no
  filter by person, and no button that changes anything.
- `src/api/auth.js` provides the three calls for a session, and the shared HTTP
  client attaches the token once one is set.
- `GET /api/students/{id}/subjects` was added for this: the subjects of one
  student, rather than the whole catalogue.

**auth-service, the fourth microservice, set up in part 1**
- The module, its Swagger page and its healthcheck on port 8083.
- It has a **database of its own**, `authdb`, in the same PostgreSQL container,
  created by `docker/postgres-init/01-create-auth-db.sql`, so an account and a
  mark are never in the same schema.
- The `spring-security-crypto` dependency for `BCryptPasswordEncoder`.
- The gateway already routes `/api/auth/**` to it, and `docker compose up`
  starts it with the rest.

**Docker**
- A multi stage Dockerfile per service, healthchecks, startup ordering.
- nginx serving the bundle and proxying `/api` to the gateway.
- `docker-compose.yml` with PostgreSQL and overridable host ports.

**Tests — 71, all passing**

| Class | Tests |
|---|---|
| `StudentServiceTest` | 13 |
| `SubjectServiceTest` | 12 |
| `GradeServiceTest` | 15 |
| `StudentControllerTest` | 12 |
| `GradeControllerTest` | 8 |
| `StudentRepositoryTest` | 7 |
| context tests, one per module | 4 |

---

### Part 2 — Bogdan — **DONE**

Rista Bogdan-Nicolae implemented the reports and login services, their React
screens and the tests for both.

#### A. reports-service — the analytics

**Reports over HTTP**
- `GradeView` carries the student, the subject, its credits, the mark and the
  `passing` flag. `GradesClient` reads these records from grades-service with
  Spring `RestClient`. The module has no datasource.
- `ReportController` publishes five GET endpoints under `/api/reports`.
  `AuthClient` forwards the bearer token to `GET /api/auth/me` before the
  controller asks for any grades.
- `/students/{id}/average` returns a `StudentAverage` to a teacher or to that
  student. A single list of grades gives the student's figures and position.
  If the id is absent, a filtered request distinguishes an ungraded student
  from an unknown one. Only the student's own results leave the service.
- `/ranking` returns a list of `RankingEntry` records. `/overview` returns an
  `OverallReport` with the numbers of graded students, subjects covered and
  grades, both averages, the pass rate and the top student.
- `/subjects/{id}/statistics` returns a `SubjectStatistics` record with the
  count, average, highest and lowest marks and pass rate.
  `/subjects/{id}/distribution` returns ten `GradeDistribution` records in
  order, each with a `value` and a `count`. Both calls use the subject filter.
- The class and subject reports require a teacher. The global exception
  handler keeps the grades-service error format, including 404 for an unknown
  id and 503 when one of the services it calls is unavailable.

**Calculations in `ReportService`**
- The simple average is the sum of the marks divided by their count. The
  weighted average is `sum(grade × credits) / sum(credits)`. Both include
  failed marks. The overall figures use all grades directly.
- The pass rate is `100 × passing grades / grades`. Only marks with
  `passing = true` earn credits.
- Ranking compares the unrounded fractions, highest first. Equal values share
  a position, for example 1, 1, 3. Student id in ascending order breaks ties
  for display and selects the first entry on the overview.
- Averages and percentages are rounded once, to two decimals with `HALF_UP`.
  Counts start at zero. Undefined averages, rates, extremes and positions
  are `null`. Only students with graded credits enter the ranking.
- With the demo data, 5 students have 10 marks and 90% pass. Maria Ionescu
  is first with 9.50. Catalina Ungurean has 9.00 simple and 145/16 = 9.0625
  weighted, shown as 9.06. Mobile and Cloud Applications has one 4 and one
  9, an average of 6.50 and a pass rate of 50%.

**React reports**
- `src/api/reports.js` uses the shared HTTP client. `ReportsPage` reuses
  `useAsyncList`, the stat cards, tables, avatars, grade badges, empty
  states and error messages. Failed requests can be retried.
- Teachers see the ranking table and a horizontal Recharts bar chart.
  Picking a subject updates its statistics and histogram from 1 to 10.
- Students see their averages, credits earned, marks by subject, pass rate
  and position. Their browser never requests the class ranking.

#### B. auth-service — accounts and login

**The database**
- Flyway runs `V1__create_users.sql` on `authdb`. Hibernate validates the
  `users` and `revoked_tokens` tables. The migration seeds the six demo
  accounts listed under [How to run it](#how-to-run-it).
- Each `User` has a unique lowercase username, BCrypt password hash, full
  name, role and enabled flag. `studentId` is null for a teacher and a
  positive id from grades-service for a student. There is no cross-database
  foreign key.
- Only a teacher can use `POST /api/auth/users`. Supply `username`, `password`,
  `fullName`, `role` and, for a student, `studentId`. Usernames accept 3–80
  letters (A–Z, a–z), digits, dots, underscores or hyphens. Passwords require
  8–72 characters and at most 72 UTF-8 bytes. The service checks the student
  over HTTP and hashes the password with `BCryptPasswordEncoder`.

**Login and logout**
- `POST /api/auth/login` accepts a JSON username and password. Wrong credentials
  and disabled accounts get the same 401. A successful response contains
  `id`, `username`, `displayName`, `role`, `studentId`, `token` and `expiresAt`.
- `GET /api/auth/me` returns the same session details without the token after
  checking its signature, claims, revocation and the current account.
- `POST /api/auth/logout` records that token's id and expiry in `revoked_tokens`.
  Other logins stay active. Each logout also removes expired entries.
- Both services publish Swagger UI with Bearer authentication. Log in on
  the auth page and paste just the token into **Authorize** on either page.
  Actuator health remains public.

For example, after creating a new student in the Students page, a teacher
can send the following body to `POST /api/auth/users`. Replace `6` with
the student's actual id and choose a new password.

```json
{
  "username": "ana.pop",
  "password": "Example123",
  "fullName": "Ana Pop",
  "role": "STUDENT",
  "studentId": 6
}
```

**React login**
- `LoginPage` validates the form and calls `authApi.login`. `AuthContext`
  keeps the token in the tab's `sessionStorage`, installs it in the HTTP
  client before calling `authApi.me` on refresh and waits for validation
  before rendering the signed-in pages.
- A teacher lands on Students. A student lands on their record. The router
  redirects a different student id before loading it. Subject and grade
  lists use the signed-in student's own id.
- The header's **Log out** button calls the server and clears the session.
  Expiry and a 401 on a signed-in request return the user to login. A bad
  password leaves the error on the login form.

**Docker**
- Compose passes `APP_GRADES_SERVICE_URL` to both services and
  `APP_AUTH_SERVICE_URL` to reports-service. The local defaults are
  `http://localhost:8081` and `http://localhost:8083`. In Docker the hosts
  are `grades-service` and `auth-service`.
- Reports waits for both services' healthchecks. The auth container reads
  `JWT_SECRET` and `JWT_EXPIRATION_MINUTES` from the environment.
- The gateway and grades-service allow browser requests from `localhost`
  and `127.0.0.1` on the configured front end port and Vite's port 5173.

#### JWT contract for part 3

Use `Authorization: Bearer <token>`. `JwtService` issues signed JJWT tokens
using **HS256**. `JWT_SECRET` is standard Base64 encoding of a 32-byte random
key. Decode it before use. An empty value generates a new key at startup,
so restarting auth-service ends existing sessions. For local verification
in the gateway, supply the same secret to both services via the environment.
Keep it out of Git and the browser. `JWT_EXPIRATION_MINUTES` defaults to 60
and must be positive.

| Claim | Type | Meaning |
|---|---|---|
| `iss` | string | `auth-service` |
| `sub`, `username` | string | the same lowercase username |
| `userId` | number | account id in `authdb` |
| `role` | string | `TEACHER` or `STUDENT` |
| `studentId` | number | academic id for a student, absent for a teacher |
| `iat`, `exp` | number | issued and expiry times in Unix seconds |
| `jti` | string | a new UUID for every login |

The gateway can forward the bearer header directly to auth-service at
`GET /api/auth/me` for each protected request, as reports-service does.
Use the internal service URL to avoid routing back through the gateway.
A 200 supplies the current identity. Reject missing, invalid, expired or
revoked tokens with 401, deny the wrong role or student id with 403, and
fail closed if the check is unavailable. Leave login public.

If validating locally as well, allow only HS256, verify the signature,
issuer, required claims and `iat <= now < exp`, and match the account and
student ids to their roles. A signature alone cannot detect logout or a
disabled account. Check `/me` before serving a protected response, including
a cache hit. Keep personal responses separate per student.

**Tests — 82 new Maven tests, all passing**

| Class | Executed | Passed |
|---|---:|---:|
| `ReportServiceTest` | 16 | 16 |
| `ReportControllerTest` | 24 | 24 |
| `AuthServiceTest` | 6 | 6 |
| `JwtServiceTest` | 11 | 11 |
| `AuthControllerTest` | 25 | 25 |
| **New in part 2** | **82** | **82** |

- The Maven Surefire reports from `clean verify` show **153/153** across
  all four modules, with no failures, errors or skips. The existing
  `ReportsServiceApplicationTests` and `AuthServiceApplicationTests` each
  passed once and are already counted in part 1.
- Mockito covers the calculations and credential checks. MockMvc covers
  all nine endpoints, access rules, error responses and OpenAPI. The auth
  integration tests run the Flyway migration on H2 and verify every demo
  password and student id.
- `frontend/tests/session.spec.js` passed **8/8** Playwright tests with
  mocked API responses. The production build passed after `npm ci`.
- Verified the running Docker stack through the gateway and in Chrome,
  including both roles, session restoration, logout, CRUD, the demo reports,
  both charts and Swagger UI. Stopping grades-service produced a readable
  503 and retry worked after the service restarted.

---

### Part 3 — member 3 — **TO DO**

The gateway, the infrastructure and the written documentation.
Routing already works; the rest is here.

**api-gateway**
- **Enforce the login**: validate the JWT issued by auth-service on every route,
  reject anything without a valid token with 401, and check the role for the
  routes that need one. Check ownership on student requests and make sure
  academic services cannot be reached around the gateway.
- Keep the existing `/api/auth/**` route, leaving login itself public.
- A rate limiting filter.
- One Swagger page aggregating all four services, so the examiner opens a
  single URL.
- A global error handler, so a service that is down produces clean JSON instead
  of a Netty stack trace.
- Routing tests with `WebTestClient` against stub backends.

**Resilience, per route** — the part the course rewards most
- A **circuit breaker**, a **retry** and a **timeout** on each route, with
  Resilience4j, which Spring Cloud Gateway supports directly.
- A **fallback answer**, so when grades-service is down the user is told that
  the service is unavailable instead of waiting on a request that hangs.
- Demonstrate gateway recovery by stopping one service and showing which
  requests still work. Part 2 already handles unavailable services for reports.

**Caching the reports**
- The reports are recomputed from the raw marks on every single call. Cache the
  answers of `/api/reports/**` at the gateway for a short while.
- Measure it before and after; the difference is a real number to put in the
  documentation.

**End to end tests**
- The automated tests in parts 1 and 2 exercise individual services and the
  front end with mocked HTTP responses. The full-stack check still needs
  its own automated suite in the repository.
- Drive the whole stack, browser → gateway → service → database, with
  Testcontainers or against a running `docker compose`.
- Add that suite to the GitHub Actions workflow, so a broken container fails
  the build.

**Documentation, in `docs/`** — what the course grades hardest
- architecture, with the diagrams;
- the inputs and the explanation of the outputs;
- **the description of the implementation down to each method**;
- the directory structure and the role of each file;
- significant screenshots of the running application;
- the test suite and its results;
- precisely who did what;
- written in the style of the application chapter of a bachelor thesis.

The code carries short comments saying what each class and method does, which
are a starting point for the method by method description, not a substitute
for it. The written documentation has to explain the how and the why.

### Order of work

Parts 1 and 2 are complete. Part 3 can use the existing routes and the
[JWT contract](#jwt-contract-for-part-3) to enforce access at the gateway.

---

## API reference

Swagger UI is available for [grades](http://localhost:8081/swagger-ui.html),
[reports](http://localhost:8082/swagger-ui.html) and
[auth](http://localhost:8083/swagger-ui.html). The browser uses the gateway
on port 8080 by default.

| Method | Path | What it does |
|---|---|---|
| GET | `/api/students` | list; `?name=` searches, `?studyYear=` filters |
| GET | `/api/students/{id}` | one student |
| GET | `/api/students/{id}/grades` | that student's grades |
| GET | `/api/students/{id}/subjects` | only the subjects that student has a grade in |
| POST | `/api/students` | create, 201 |
| PUT | `/api/students/{id}` | update |
| DELETE | `/api/students/{id}` | delete with their grades, 204 |
| GET | `/api/subjects` | list; `?name=` searches, `?semester=` filters |
| GET | `/api/subjects/{id}` | one subject |
| GET | `/api/subjects/{id}/grades` | that subject's grades |
| POST | `/api/subjects` | create, 201 |
| PUT | `/api/subjects/{id}` | update |
| DELETE | `/api/subjects/{id}` | delete with its grades, 204 |
| GET | `/api/grades` | list; `?studentId=` or `?subjectId=` narrows it |
| GET | `/api/grades/{id}` | one grade |
| POST | `/api/grades` | award, 201 |
| PUT | `/api/grades/{id}` | update |
| DELETE | `/api/grades/{id}` | delete, 204 |
| POST | `/api/auth/login` | exchange `username` and `password` for a JWT and account details |
| POST | `/api/auth/logout` | revoke the current bearer token, 204 |
| GET | `/api/auth/me` | validate the token and return the active account and expiry |
| POST | `/api/auth/users` | create a teacher or student account, teacher only, 201 |
| GET | `/api/reports/students/{id}/average` | averages, credits, pass rate and position, teacher or that student |
| GET | `/api/reports/subjects/{id}/statistics` | grade count, average, highest, lowest and pass rate, teacher only |
| GET | `/api/reports/subjects/{id}/distribution` | counts for every grade from 1 to 10, teacher only |
| GET | `/api/reports/ranking` | students ordered by weighted average, teacher only |
| GET | `/api/reports/overview` | class figures and top student, teacher only |

### Status codes

| Code | When |
|---|---|
| 200 | successful read, update or login |
| 201 | a record or account was created |
| 204 | a record was deleted or the current token was revoked |
| 400 | invalid payload or report id, including inconsistent role and student id |
| 401 | wrong credentials, disabled account, or missing, invalid, expired or revoked token |
| 403 | the signed-in user cannot perform the operation or read that report |
| 404 | the student, subject, grade or endpoint does not exist |
| 405 | the HTTP method is unsupported on an auth or reports endpoint |
| 409 | duplicate username, e-mail, registration number, subject code or student and subject pair |
| 503 | reports cannot reach grades or auth, or auth cannot verify the student id with grades |

The three services use the following error format. Validation failures
include `fieldErrors` when individual fields were rejected.

```json
{
  "timestamp": "2026-12-14T11:20:31.512+02:00",
  "status": 400,
  "error": "Bad Request",
  "message": "The submitted data is not valid",
  "path": "/api/students",
  "fieldErrors": { "email": "E-mail must be a valid address" }
}
```

---

## Conventions

- Java packages: `ro.tpjad.<module>`.
- Comments are short, one or two lines, saying what a class or a method does, and
  a `//` note only where the code is not obvious on its own.
- Commit messages: `<module>: what changed`, for example
  `reports-service: add weighted average`.
- One branch per part, `catalina`, `part2-reports-auth` and `part3-gateway`,
  merged into `main` through a pull request, so everybody sees the others' code.
