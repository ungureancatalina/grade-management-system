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

**Reports** *(part 2)*
- average per student, weighted by credits
- ranking of students
- statistics per subject: average, highest, lowest, pass rate
- a histogram of the grade distribution and a chart of the ranking

**Accounts** *(part 2 and 3)*
- log in and log out
- two roles. A **teacher** sees and changes everything, exactly as the
  application works today. A **student** sees only their own record: their own
  marks, only the subjects they have been graded on, and reports about
  themselves, with nothing to add, edit or delete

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
                     │      localhost:8080      │  checks the login token
                     └──┬────────┬────────┬─────┘
        /api/students   │        │        │   /api/auth/**
        /api/subjects   │        │        └──────────────────┐
        /api/grades     │        │ /api/reports/**           │
          ┌─────────────▼──┐  ┌──▼───────────────┐  ┌────────▼───────┐
          │ grades-service │◄─┤  reports-service │  │  auth-service  │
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

Four things make the system genuinely distributed, rather than one web app:

1. the browser talks only to the **gateway**, which routes to the right service;
2. **reports-service has no database of its own** — it asks grades-service for
   the raw marks over HTTP and computes everything from the answer;
3. **auth-service keeps its own database**, so an account and a mark never
   share a schema, exactly as separate services should;
4. **auth-service** issues the token, and the gateway checks it on every request
   before it reaches any other service.

### Technologies

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 |
| Persistence | Spring Data JPA over Hibernate, Flyway migrations |
| Database | PostgreSQL 16 |
| Gateway | Spring Cloud Gateway |
| Service to service | HTTP, Spring `RestClient` |
| Front end | React 19, React Router 7, Vite |
| API documentation | springdoc OpenAPI 3, Swagger UI |
| Tests | JUnit 5, Mockito, MockMvc, H2 |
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
| Database | `localhost:5432`, db `gradesdb`, user `grades`, password `grades` |

The database starts with five students, five subjects and ten grades, inserted
by the Flyway migration `V2__seed_demo_data.sql`. Delete that file for an empty
database. `docker compose down` stops everything, `-v` also wipes the data.

**If a port is already taken on your machine**, copy `.env.example` to `.env`
and change the value there; `.env` is not committed, so everybody can have their
own. On Catalina's machine Jenkins holds 8080, so her `.env` says
`GATEWAY_PORT=8090`. Inside Docker the gateway always listens on 8080, so
nothing else is affected. For `npm run dev`, set the matching `VITE_API_TARGET`
in `frontend/.env`.

### From the IDE, for development

```bash
docker compose up -d postgres          # only the database
```

Then run `GradesServiceApplication`, `ReportsServiceApplication`,
`AuthServiceApplication` and `ApiGatewayApplication`, and:

```bash
cd frontend
npm install
npm run dev                            # http://localhost:5173
```

### Build and test

The Maven wrapper is committed, so **Maven does not need to be installed** —
only JDK 21 and Node 22.

```bash
./mvnw clean verify        # Linux, macOS, Git Bash
mvnw.cmd clean verify      # Windows
```

---

## The three parts

The project is split into three parts, one per team member. Each person writes
the tests for their own code.

### Part 1 — Catalina — **DONE**

The skeleton everybody else builds on, plus the first service end to end.
`docker compose up --build` already brings the whole system up.

**Repository and build**
- Maven parent with the four modules, committed Maven wrapper, `.gitignore`,
  `.gitattributes`, GitHub Actions building both halves on every push.

**grades-service, complete** — the module that owns the database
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
- One stylesheet of design tokens, so the pages of parts 2 and 3 need no new CSS.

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
- Only grades-service holds a connection. reports-service has no datasource at
  all; it reads the data over HTTP. That is what makes the system distributed
  rather than one application with a database attached.

**Prepared for both roles, before the login exists**
- `src/auth/AuthContext.jsx` is the only place the front end learns who is using
  it. It hands every page a role and, for a student, their id.
- Every page already obeys that role: a student gets their own record as their
  home page, only the subjects they have a grade in, only their own marks, no
  filter by person, and no button that changes anything.
- `src/api/auth.js` holds the three calls auth-service will answer, and the HTTP
  client already attaches the token to every request once one is set.
- `components/RoleSwitcher.jsx` stands in for the login page, so both sides can
  be used and demonstrated today. It is marked for deletion in part 2.
- `GET /api/students/{id}/subjects` was added for this: the subjects of one
  student, rather than the whole catalogue.

**auth-service, the fourth microservice, as a skeleton**
- The module exists, builds and starts on port 8083, with its own Swagger page
  and `/api/auth/ping` answering through the gateway.
- It has a **database of its own**, `authdb`, in the same PostgreSQL container,
  created by `docker/postgres-init/01-create-auth-db.sql`, so an account and a
  mark are never in the same schema.
- `spring-security-crypto` is already a dependency, which is what gives
  `BCryptPasswordEncoder` without locking every endpoint before a login exists.
- The gateway already routes `/api/auth/**` to it, and `docker compose up`
  starts it with the rest.
- Everything inside it is marked `TODO`: the accounts, the hashing and the
  token are part 2.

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

### Part 2 — member 2 — **TO DO**

Two services: the reports, and the login as a microservice of its own.
Both skeletons for reports already boot and are wired; auth-service is new.

#### A. reports-service — the analytics

The module starts, has Swagger, and `GradesClient` already performs the HTTP
calls to grades-service. What is missing:

**Backend**
- `service/ReportService.java`, computing from the `List<GradeView>` the client
  returns:
  - average per student, simple and **weighted by credits**;
  - ranking of students by weighted average;
  - statistics per subject: average, highest, lowest, pass rate;
  - the **distribution of marks**, how many students got each value from 1 to 10;
  - overall figures: students graded, global pass rate.
- DTOs: `StudentAverage`, `SubjectStatistics`, `RankingEntry`,
  `GradeDistribution`, `OverallReport`.
- `controller/ReportController.java`:
  - `GET /api/reports/students/{id}/average`
  - `GET /api/reports/subjects/{id}/statistics`
  - `GET /api/reports/subjects/{id}/distribution`
  - `GET /api/reports/ranking`
  - `GET /api/reports/overview`
- A `@RestControllerAdvice` turning a failed call to grades-service into HTTP 503
  with a clear message, so the UI can say the data source is down.
- Delete `controller/HealthController.java` once the real endpoints exist.

**Front end**
- `src/api/reports.js`, built like `students.js`.
- Replace `src/pages/reports/ReportsPage.jsx` with the real screens:
  - a ranking table, and a **bar chart of the ranking**;
  - a per subject panel with the statistics and a **histogram of the grade
    distribution**, the ten bars from 1 to 10;
  - the overall figures in the stat cards that are already on the page.
- Charts with [Recharts](https://recharts.org); reuse `useAsyncList`,
  `StatusMessage`, `EmptyState` and the existing `.panel`, `.stat`, `.table`
  classes, so no new CSS is needed.

#### B. auth-service — the login, as a new microservice

The module already exists as a skeleton: it builds, starts on port 8083,
connects to its own database `authdb`, publishes a Swagger page and answers
`/api/auth/ping` through the gateway. Build the rest of it like grades-service,
same package layout and same error handling.

**Backend**
- Entity `User`: username, password hash, full name, role, enabled.
- Role enum with two values: `TEACHER`, who may read and change everything, and
  `STUDENT`, who may only read their own record. The front end already behaves
  this way, so nothing on the pages has to change.
- Passwords hashed with **BCrypt**, never stored in clear.
- Flyway migration creating the table, one teacher account and one account
  per seeded student, so the demo can show both sides.
- Endpoints:
  - `POST /api/auth/login` — username and password in, a **JWT** out, with the
    role and an expiry;
  - `POST /api/auth/logout` — invalidates the token;
  - `GET /api/auth/me` — who the current token belongs to;
  - `POST /api/auth/users` — create an account, teacher only.
- Turn Flyway back on in `application.yml` once `V1__create_users.sql`
  exists; it is off only because the migration folder is empty.
- Delete `controller/HealthController.java` when the real controller lands.

**Front end** — most of this is already done, see part 1
- `src/api/auth.js` already holds the three calls, and `src/api/client.js`
  already attaches the token to every request once one is set.
- `src/auth/AuthContext.jsx` is the single place that knows who is signed in.
  Replace `restoreSession` with `authApi.me()`, and have the login page call
  `signIn` with what `authApi.login` returned.
- What is actually left: **the login page itself**, a log out button in the
  header where `Layout.jsx` marks the spot, and sending the user back to the
  login page on a 401.
- The role aware pages are finished. Nothing on them has to change.

**Tests**
- Unit tests for the calculations with a mocked `GradesClient`: averages,
  weighted averages, pass rate, distribution, empty list, a student with no
  grades.
- Unit tests for the authentication: correct password, wrong password, unknown
  user, expired token.
- MockMvc tests for both controllers.

---

### Part 3 — member 3 — **TO DO**

The gateway, the infrastructure and the written documentation.
Routing already works; the rest is here.

**api-gateway**
- **Enforce the login**: validate the JWT issued by auth-service on every route,
  reject anything without a valid token with 401, and check the role for the
  routes that need one. This is the piece that makes the login real, because the
  gateway is the only door into the system.
- Route `/api/auth/**` to auth-service, leaving login itself public.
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
- Today one service dying takes the whole application down with it. This is
  what makes it degrade instead, and it demonstrates well: stop one container
  in front of the examiner and the application keeps standing.

**Caching the reports**
- The reports are recomputed from the raw marks on every single call. Cache the
  answers of `/api/reports/**` at the gateway for a short while.
- Measure it before and after; the difference is a real number to put in the
  documentation.

**End to end tests** — nobody else covers this
- Part 1 tests stop at grades-service and part 2 tests stop at reports-service.
  Nothing yet proves the four services work together.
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

Parts 2 and 3 both start from what part 1 produced and can be written at the
same time. The one thing to agree on early is the **shape of the token**, since
part 2 issues it and part 3 checks it.

---

## API reference

Live documentation: `http://localhost:8081/swagger-ui.html`.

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

### Status codes

| Code | When |
|---|---|
| 400 | the payload failed validation; the body lists the rejected fields |
| 404 | the student, subject or grade does not exist |
| 409 | duplicate e-mail, registration number or subject code, or a second grade for the same student and subject |
| 401 | *(part 2 and 3)* missing or invalid login token |
| 503 | *(part 2)* reports-service could not reach grades-service |

Every error has the same shape:

```json
{
  "timestamp": "2026-12-14T11:20:31.512+02:00",
  "status": 409,
  "error": "Conflict",
  "message": "A student with e-mail andrei.popescu@student.ro already exists",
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
