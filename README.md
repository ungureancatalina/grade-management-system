# Grade Management System

Distributed web application for managing students, subjects and grades.
University project for **TPJAD** (Java Technologies for Distributed Applications),
team G4, three members.

---

## What the application does

A faculty secretary opens one web page and can:

1. add, edit, delete and **search** students;
2. add, edit and delete **subjects** (courses);
3. **award grades** to students for subjects, one grade per student and subject;
4. see every grade of a student, with their average, on the student page;
5. read **reports**: averages weighted by credits, pass rates per subject and a
   ranking of students.

Points 1 to 4 are served by `grades-service`, point 5 by `reports-service`.
The browser never talks to either of them directly: everything goes through
`api-gateway`, which is what makes this a distributed application rather than a
single web app.

---

## Architecture

```
                 ┌──────────────────────────┐
                 │   React front end        │
                 │   localhost:3000         │
                 └────────────┬─────────────┘
                              │ /api/**  (HTTP)
                 ┌────────────▼─────────────┐
                 │   api-gateway            │  Spring Cloud Gateway
                 │   localhost:8080         │  single entry point
                 └───────┬──────────┬───────┘
         /api/students   │          │   /api/reports/**
         /api/subjects   │          │
         /api/grades     │          │
            ┌────────────▼───┐  ┌───▼────────────────┐
            │ grades-service │◄─┤  reports-service   │
            │ localhost:8081 │  │  localhost:8082    │
            │ owns the data  │  │  no database       │
            └───────┬────────┘  └────────────────────┘
                    │ JDBC
            ┌───────▼────────┐
            │  PostgreSQL    │
            │  localhost:5432│
            └────────────────┘
```

Two things make the system genuinely distributed:

* the **browser to gateway** hop, and the gateway's routing to two separate
  processes;
* the **reports-service to grades-service** hop: reports-service has no database
  at all, it asks grades-service for the raw grades over HTTP and computes
  everything from the answer.

### Technologies

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 |
| Persistence | Spring Data JPA over Hibernate, Flyway migrations |
| Database | PostgreSQL 16 |
| Gateway | Spring Cloud Gateway (reactive) |
| Service to service | HTTP, Spring `RestClient` |
| Front end | React 19, React Router 7, Vite |
| API docs | springdoc OpenAPI 3, Swagger UI |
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

### Everything at once, with Docker (recommended)

```bash
docker compose up --build
```

Then open:

| What | Address |
|---|---|
| Application | http://localhost:3000 |
| Gateway | http://localhost:8080/api/students |
| Swagger, grades | http://localhost:8081/swagger-ui.html |
| Swagger, reports | http://localhost:8082/swagger-ui.html |
| Database | `localhost:5432`, db `gradesdb`, user `grades`, password `grades` |

The database starts with five students, five subjects and ten grades, inserted
by the Flyway migration `V2__seed_demo_data.sql`. Delete that file if you want
an empty database.

**If a port is already taken on your machine**, copy `.env.example` to `.env`
and change the value; `.env` is not committed, so everybody can have their own.
On Catalina's machine Jenkins holds 8080, so her `.env` says `GATEWAY_PORT=8090`
and the gateway is reachable at `http://localhost:8090` there. Inside the Docker
network the gateway always listens on 8080, so the front end and the services
are unaffected. For `npm run dev`, set the matching `VITE_API_TARGET` in
`frontend/.env`.

Stop everything with `docker compose down`, and add `-v` to wipe the database
volume too.

### From the IDE, for development

1. Start only the database:
   ```bash
   docker compose up -d postgres
   ```
2. Run the three Spring Boot applications, in this order:
   `GradesServiceApplication`, `ReportsServiceApplication`, `ApiGatewayApplication`.
3. Start the front end:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   The UI is then on http://localhost:5173 and Vite forwards `/api` to the
   gateway on 8080.

### Build and test from the command line

The Maven wrapper is committed, so **Maven does not need to be installed**:

```bash
./mvnw clean verify        # Linux, macOS, Git Bash
mvnw.cmd clean verify      # Windows cmd or PowerShell
```

Only a JDK 21 and Node 22 are required.

---

## Repository layout

```
grade-management-system/
├── pom.xml                      parent, declares the three modules
├── docker-compose.yml           postgres + 3 services + front end
├── mvnw, mvnw.cmd, .mvn/        Maven wrapper
│
├── grades-service/              ← part 1, DONE
│   └── src/main/java/ro/tpjad/grades/
│       ├── entity/              Student, Subject, Grade
│       ├── repository/          Spring Data JPA repositories
│       ├── service/             business rules
│       ├── controller/          REST endpoints
│       ├── dto/                 request and response records
│       ├── mapper/              entity to DTO conversion
│       ├── exception/           404, 409, 400 handling
│       └── config/              OpenAPI, CORS
│   └── src/main/resources/db/migration/   Flyway SQL
│   └── src/test/                64 tests
│
├── reports-service/             ← part 2, SKELETON
│   └── src/main/java/ro/tpjad/reports/
│       ├── client/              GradesClient, HTTP calls, ready
│       ├── dto/                 GradeView, the shared contract
│       ├── service/             EMPTY, to be written
│       ├── controller/          only a ping endpoint
│       └── config/              RestClient, OpenAPI, ready
│
├── api-gateway/                 ← part 3, SKELETON
│   └── src/main/resources/application.yml   routes, working
│
├── frontend/
│   └── src/
│       ├── api/                 client.js, students.js, subjects.js, grades.js
│       ├── components/          Layout, Modal, ConfirmDialog, Field, ...
│       ├── hooks/               useAsyncList
│       ├── pages/students/      DONE
│       ├── pages/subjects/      DONE
│       ├── pages/grades/        DONE
│       └── pages/reports/       placeholder, part 2
│
├── docker/                      one Dockerfile per service + nginx.conf
└── docs/                        documentation, part 3
```

---

## Work split between the three of us

Each part is roughly 1200 to 1400 lines. **Every person writes the tests for
their own code**, so nobody waits on anybody else to prove their part works.

### Part 1 — skeleton, grades service and its screens — **Catalina** ✅ done

The scaffolding everyone else builds on, plus the first service end to end.

* repository, Maven parent with the three modules, Maven wrapper, `.gitignore`;
* **grades-service, complete**: `Student`, `Subject`, `Grade` entities, the three
  JPA repositories, the three services with their business rules, three REST
  controllers, request and response DTOs with Bean Validation, the global
  exception handler, Swagger configuration, the Flyway schema plus demo data;
* **React shell**: Vite setup, routing, layout, navigation, the shared HTTP
  client and the reusable components (`Modal`, `ConfirmDialog`, `Field`,
  `StatusMessage`, `EmptyState`, `GradeBadge`, `useAsyncList`);
* **React screens for this service**: students list with search and year filter,
  student detail page with their grades, subjects list with search and semester
  filter, grades list with filters, and the create, edit, delete forms for all
  three;
* **Docker for everything**: a Dockerfile per service, the nginx config and
  `docker-compose.yml` with PostgreSQL, so `docker compose up --build` already
  brings the full system up;
* **64 tests**: unit tests with Mockito for the three services, MockMvc tests
  for the controllers, repository tests on H2.

### Part 2 — reports service and its screens — *(member 2)*

The skeleton already boots, has Swagger, and `GradesClient` already performs the
HTTP calls to grades-service. What is missing:

**Backend, in `reports-service`:**
* `service/ReportService.java`, computing from the `List<GradeView>` the client
  returns:
  * average per student, both simple and **weighted by credits**;
  * statistics per subject: average, highest, lowest, pass rate, distribution of
    marks;
  * a ranking of students by weighted average;
  * overall figures: number of students graded, global pass rate.
* `dto/`: `StudentAverage`, `SubjectStatistics`, `RankingEntry`, `OverallReport`.
* `controller/ReportController.java`:
  * `GET /api/reports/students/{id}/average`
  * `GET /api/reports/subjects/{id}/statistics`
  * `GET /api/reports/ranking`
  * `GET /api/reports/overview`
* error handling for when grades-service is down: a `@RestControllerAdvice`
  turning a failed call into HTTP 503 with a clear message.
* Delete `controller/HealthController.java` once the real endpoints exist.

**Front end:**
* `src/api/reports.js`, built like `students.js`;
* replace `src/pages/reports/ReportsPage.jsx` with the real screens: a ranking
  table, a per subject statistics panel and a student average lookup. Reuse
  `useAsyncList`, `StatusMessage`, `EmptyState` and the `.table`, `.stat`,
  `.toolbar` classes already in `styles/index.css`.

**Tests:** unit tests for the calculations with a mocked `GradesClient`
(averages, weighted averages, pass rate, empty list, a student with no grades),
plus MockMvc tests for the controller. Aim for the same coverage as part 1.

### Part 3 — gateway, infrastructure and documentation — *(member 3)*

Routing already works; the rest of the gateway and the whole written
documentation are here.

**Gateway, in `api-gateway`:**
* authentication: Spring Security with JWT, a `/api/auth/login` route and roles
  (secretary can write, teacher can read);
* a rate limiting filter;
* one Swagger page aggregating both services, so the examiner opens a single URL;
* a global error handler, so a service that is down produces clean JSON instead
  of a Netty stack trace;
* request logging with a correlation id forwarded to both services;
* routing tests with `WebTestClient` against stub backends.

**Infrastructure:**
* GitHub Actions in `.github/workflows/`: `mvnw verify` plus `npm run build` on
  every push;
* an end-to-end test that runs against `docker compose`, covering the full path
  browser → gateway → service → database.

**Documentation, in `docs/`** — this is the part the course grades hardest:
* architecture, with the diagrams;
* inputs and outputs of every endpoint;
* **description of the implementation down to each method**, as the course
  requires;
* directory structure and the role of each file;
* significant screenshots of the running application;
* the test suite and its results;
* **who did what**, precisely;
* written in the style of the application chapter of a bachelor thesis.

### Order of work

Parts 2 and 3 are independent of each other and both start from what part 1
already produced, so they can be written at the same time. Nobody is blocked:
`docker compose up --build` works today.

---

## API reference

Full, live documentation: `http://localhost:8081/swagger-ui.html`.

### Students — `/api/students`

| Method | Path | What it does |
|---|---|---|
| GET | `/api/students` | list; `?name=pop` searches, `?studyYear=2` filters |
| GET | `/api/students/{id}` | one student |
| GET | `/api/students/{id}/grades` | that student's grades |
| POST | `/api/students` | create, 201 |
| PUT | `/api/students/{id}` | update |
| DELETE | `/api/students/{id}` | delete, with their grades, 204 |

### Subjects — `/api/subjects`

| Method | Path | What it does |
|---|---|---|
| GET | `/api/subjects` | list; `?name=data` searches, `?semester=1` filters |
| GET | `/api/subjects/{id}` | one subject |
| GET | `/api/subjects/{id}/grades` | that subject's grades |
| POST | `/api/subjects` | create, 201 |
| PUT | `/api/subjects/{id}` | update |
| DELETE | `/api/subjects/{id}` | delete, with its grades, 204 |

### Grades — `/api/grades`

| Method | Path | What it does |
|---|---|---|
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
| 409 | duplicate e-mail, registration number, subject code, or a second grade for the same student and subject |
| 503 | *(part 2)* reports-service could not reach grades-service |

Every error has the same JSON shape:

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

### Example

```bash
# add a student
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Ana","lastName":"Pop","email":"ana.pop@student.ro",
       "registrationNumber":"SDI2026099","studyYear":1}'

# search
curl "http://localhost:8080/api/students?name=pop"

# award a grade
curl -X POST http://localhost:8080/api/grades \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"subjectId":1,"value":9,"examDate":"2026-02-05"}'
```

---

## Tests

```bash
./mvnw test
```

Current state, all green:

| Test class | Tests | What it proves |
|---|---|---|
| `StudentServiceTest` | 13 | sorting, search, duplicate e-mail and registration number, normalisation, delete |
| `SubjectServiceTest` | 10 | sorting, duplicate code, update, search, delete |
| `GradeServiceTest` | 15 | one grade per student and subject, unknown parents, flattening, pass or fail |
| `StudentControllerTest` | 10 | routing, JSON shape, validation errors, 404, 409, 201, 204 |
| `GradeControllerTest` | 8 | filters, marks out of range, future exam date, 409 |
| `StudentRepositoryTest` | 7 | the JPQL queries on a real database, cascade delete |
| `GradesServiceApplicationTests` | 1 | the context starts and the mappings match the schema |
| `ReportsServiceApplicationTests` | 1 | the skeleton starts |
| `ApiGatewayApplicationTests` | 1 | the routes parse |
| **Total** | **66** | |

Unit tests use Mockito, controller tests use MockMvc with mocked services, and
repository tests run on an in-memory H2 database, so no container is needed for
`./mvnw test`.

---

## Conventions

* Java packages: `ro.tpjad.<module>`.
* Every public class and method carries a Javadoc comment; the documentation in
  `docs/` is written from those.
* Commit messages: `<module>: what changed`, for example
  `reports-service: add weighted average`.
* One branch per part, `part2-reports` and `part3-gateway`, merged into `main`
  through a pull request so everybody sees the others' code.
