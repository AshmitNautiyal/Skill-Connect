# SkillConnect – Course Registration Platform

> A full-stack online course registration platform built with **React**, **Spring Boot microservices**, **Spring Cloud Gateway**, **Spring Data JPA**, **PostgreSQL** and **JWT** authentication.

SkillConnect lets **students** browse training courses, search by name or category, view course details, enroll and track their enrollments. **Administrators** manage the course catalogue from a dashboard where they can add, update and delete courses and see how many students are in each course.

The backend is split into independent microservices (**Auth**, **Course** and **Enrollment**) behind an **API Gateway**. Each service owns its own table. Before saving an enrollment, the Enrollment Service checks with the Course Service over REST that the course exists.

**Highlights**
- 3 Spring Boot microservices + API Gateway, with layered `controller → service → repository` design
- JWT login with BCrypt-hashed passwords and `STUDENT` / `ADMIN` role-based access
- REST call from the Enrollment Service to the Course Service, with clear 404 / 409 / 503 handling
- Validation on both the React forms and the backend (Bean Validation), with consistent JSON error responses
- 67 automated tests (50 backend: JUnit 5 + Mockito + MockMvc; 17 frontend: Vitest + React Testing Library)
- Full documentation: [API reference](docs/API.md), [test cases & results](docs/TEST_CASES.md), [database script](database/schema.sql), [screenshots](docs/screenshots), [project description](docs/PROJECT_DESCRIPTION.md)

**Contents:** [Technology stack](#1-technology-stack) · [Project structure](#2-project-structure) · [Features](#3-features) · [Running locally](#4-running-the-project-locally) · [Demo flow](#5-suggested-demo-flow) · [Database](#6-database-design) · [Security](#7-security-design) · [Testing](#8-testing) · [Screenshots](#9-screenshots)

```
React (Vite, port 5173)
   │  /api/**  (Vite dev proxy)
   ▼
API Gateway – Spring Cloud Gateway (8080)
   ├── /api/auth/**         → Auth Service        (8081) ── users table
   ├── /api/courses/**      → Course Service      (8082) ── courses table
   └── /api/enrollments/**  → Enrollment Service  (8083) ── enrollments table
                                   │
                                   └── RestTemplate: GET /api/courses/{id}  → Course Service
                                       (verifies the course exists before enrolling)
                                              ▼
                                   PostgreSQL (database: skillconnect)
```

---

## 1. Technology stack

| Layer      | Technology |
|------------|------------|
| Frontend   | React 18, React Router 6, Axios, Vite, plain CSS |
| Backend    | Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Bean Validation, Spring Security |
| Gateway    | Spring Cloud Gateway 2023.0 (optional component – implemented) |
| Auth       | JWT (jjwt 0.12, HS256), BCrypt password hashing, roles `STUDENT` / `ADMIN` |
| Database   | PostgreSQL 15 (H2 in-memory for tests and an optional no-install profile) |
| Testing    | JUnit 5, Mockito, Spring MockMvc, MockRestServiceServer · Vitest + React Testing Library |

## 2. Project structure

```
.
├── backend/                      Maven multi-module project
│   ├── pom.xml                   parent POM (Spring Boot 3.3.5, Spring Cloud 2023.0.3)
│   ├── common-security/          shared JWT service + filter, JSON error handling, exceptions
│   ├── auth-service/             register / login / JWT issuing        (port 8081)
│   ├── course-service/           course CRUD + search                  (port 8082)
│   ├── enrollment-service/       enrollments, calls Course Service      (port 8083)
│   └── api-gateway/              Spring Cloud Gateway routes + CORS     (port 8080)
├── frontend/                     React (Vite) app                       (port 5173)
│   └── src/
│       ├── api/                  Axios client + one module per microservice
│       ├── components/           Navbar, ProtectedRoute, CourseCard, CourseForm, FormField, Alert, Spinner
│       ├── context/              AuthContext (logged-in user + token)
│       ├── pages/                Login, Register, Course list, Course details, My Enrollments,
│       │                         Admin dashboard, Add/Update course, 404
│       ├── utils/                form validation, error + format helpers
│       └── __tests__/            Vitest tests
├── database/schema.sql           PostgreSQL tables + sample courses
├── docs/
│   ├── API.md                    full API list with request/response examples
│   ├── TEST_CASES.md             test cases and results
│   └── screenshots/              screenshots of the main screens
└── scripts/start-backend.ps1     starts all four backend services
```

Each microservice follows the same layered structure: `controller → service → repository → entity`, with `dto` records for requests/responses and a `config` package for security and seed data.

## 3. Features

**Student**
- Register and log in (JWT stored in `localStorage`, attached to every request by an Axios interceptor)
- View all available courses, search by name and filter by category
- View course details and enroll (button changes to *Already Enrolled*; duplicate enrollment is rejected by the backend)
- *My Enrollments* page with course details, enrollment date and status; cancel an enrollment

**Admin**
- Log in (admin account is seeded on first start)
- Admin dashboard: course table with enrollment counts, plus totals for courses, categories, active enrollments and students
- Add, update and delete courses (form validation on the client and the server)
- View all courses

**Cross-cutting**
- Role-based access: write operations on courses are `ADMIN` only; students can only see their own enrollments
- Consistent JSON error responses (`400/401/403/404/409/503`) shown as error messages in the UI
- Success messages after register, enroll, add/update/delete course, cancel enrollment

## 4. Running the project locally

### Prerequisites

| Tool | Version | Check with |
|------|---------|------------|
| Java (JDK) | 17 or newer | `java -version` |
| Maven | 3.9 or newer | `mvn -v` |
| Node.js | 18 or newer (tested with 20) | `node -v` |
| PostgreSQL | 13 or newer (tested with 15) | optional: use the [H2 option](#no-postgresql-run-with-an-in-memory-database) instead |

**Installing Maven on Windows:** the easiest way is [Chocolatey](https://chocolatey.org/). In an *Administrator* PowerShell, run `choco install maven -y`, then open a new terminal. Without Chocolatey, download the binary zip from [maven.apache.org](https://maven.apache.org/download.cgi), unzip it (for example to `C:\tools\maven`) and add its `bin` folder to `PATH`.

### Ports used

| Component | URL |
|-----------|-----|
| Frontend (Vite) | http://localhost:5173 |
| API Gateway | http://localhost:8080 |
| Auth Service | http://localhost:8081 |
| Course Service | http://localhost:8082 |
| Enrollment Service | http://localhost:8083 |

### Step 1 – Create the database (one time)
```powershell
psql -U postgres -c "CREATE DATABASE skillconnect;"
```
If `psql` is not on your `PATH`, use its full path, for example `& "C:\Program Files\PostgreSQL\15\bin\psql.exe" -U postgres -c "CREATE DATABASE skillconnect;"`.

You don't need to create the tables. The services create them automatically on first start (`ddl-auto=update`) and add the demo accounts and six sample courses. [database/schema.sql](database/schema.sql) is there if you want to create them by hand:
```powershell
psql -U postgres -d skillconnect -f database/schema.sql
```

### Step 2 – Build the backend (one time, and again after code changes)
```powershell
cd backend
mvn clean install
```
This compiles all modules and runs the 50 backend tests on an in-memory H2 database, so PostgreSQL isn't needed for this step. It should end with `BUILD SUCCESS`.

### Step 3 – Start the backend services
From the project root, set your PostgreSQL password and run the helper script. It opens one window per service:
```powershell
$env:DB_PASSWORD = "your-postgres-password"
.\scripts\start-backend.ps1
```
Wait about 30–40 seconds until each window shows `Started ...Application`.

If PowerShell refuses to run the script ("running scripts is disabled"), allow scripts for the current window only and run the script again:
```powershell
Set-ExecutionPolicy -Scope Process Bypass
```

**Or start the services by hand**, each in its own terminal (set `$env:DB_PASSWORD` in each one):
```powershell
cd backend/auth-service;       mvn spring-boot:run
cd backend/course-service;     mvn spring-boot:run
cd backend/enrollment-service; mvn spring-boot:run
cd backend/api-gateway;        mvn spring-boot:run
```

#### Configuration (environment variables)

| Variable | Default | Used by |
|----------|---------|---------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/skillconnect` | auth, course, enrollment |
| `DB_USERNAME` | `postgres` | auth, course, enrollment |
| `DB_PASSWORD` | `postgres` | auth, course, enrollment |
| `JWT_SECRET` | development secret | auth, course, enrollment. It must be the same in all three; use a long random value outside development |
| `COURSE_SERVICE_URL` | `http://localhost:8082` | enrollment, gateway |
| `FRONTEND_ORIGIN` | `http://localhost:5173` | gateway (CORS) |

#### No PostgreSQL? Run with an in-memory database
For a quick demo, skip Step 1 and start the services with the `h2` profile. Data is lost when the services stop.
```powershell
.\scripts\start-backend.ps1 -SpringProfile h2
```
(Manual equivalent: `mvn spring-boot:run "-Dspring-boot.run.profiles=h2"` in each service folder. The gateway doesn't need it.)

### Step 4 – Start the frontend
In a new terminal:
```powershell
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**. The Vite dev server forwards every `/api` call to the API Gateway on port 8080.

### Step 5 – Log in

| Role    | Email                      | Password      |
|---------|----------------------------|---------------|
| Admin   | `admin@skillconnect.com`   | `Admin@123`   |
| Student | `student@skillconnect.com` | `Student@123` |

These demo accounts are created automatically on first start. Anyone who registers through the app becomes a `STUDENT`.

### Stopping
Close the four backend windows (or press `Ctrl+C` in each) and press `Ctrl+C` in the frontend terminal.

### Troubleshooting

| Problem | Cause / fix |
|---------|-------------|
| `password authentication failed for user "postgres"` | `DB_PASSWORD` is wrong, or wasn't set in the window that started the services. |
| `database "skillconnect" does not exist` | Run Step 1, or use the `h2` profile. |
| `Port 8080 (or 8081–8083) was already in use` | Another program, or an earlier run of a service, is using the port. Close it and start again. |
| `mvn` is not recognized | Maven isn't installed or isn't on `PATH`. Open a new terminal after installing it. |
| The UI says "Cannot reach the server" or shows a 502/503 error | The backend services are still starting or one has stopped. Check that all four windows show `Started`. |
| Logged out unexpectedly | The JWT expired (24 h by default), or services were restarted with a different `JWT_SECRET`. Log in again. |

## 5. Suggested demo flow

**Student:** Register / Login → View Courses → Search Course → View Details → Enroll → View My Enrollments

**Admin:** Login → Admin Dashboard → Add Course → Update Course → Delete Course → View Courses

## 6. Database design

| Table         | Columns | Owner service |
|---------------|---------|---------------|
| `users`       | id, name, email (unique), password (BCrypt), role, created_at | Auth |
| `courses`     | id, title, category, description, duration, trainer, fee, created_at, updated_at | Course |
| `enrollments` | id, student_id, course_id, enrollment_date, status (`ENROLLED`/`CANCELLED`), unique (student_id, course_id) | Enrollment |

`student_id` and `course_id` are plain IDs rather than foreign keys because the rows belong to other microservices; the Enrollment Service checks the course through the Course Service API instead.

## 7. Security design
- The **Auth Service** verifies the password (BCrypt) and issues a signed JWT containing user id, email, name and role.
- The **Course** and **Enrollment** services validate the JWT themselves with the shared secret (`common-security` module), so no extra network call is needed per request.
- Spring Security rules + `@PreAuthorize("hasRole('ADMIN')")` protect admin operations; service-level checks make sure a student can only read or cancel their own enrollments.
- The React app hides admin pages from students (`ProtectedRoute role="ADMIN"`), and logs the user out automatically if the backend rejects the token.

## 8. Testing

```powershell
cd backend;  mvn test        # JUnit 5 + Mockito + MockMvc (H2 in-memory, no PostgreSQL needed)
cd frontend; npm test        # Vitest + React Testing Library
```
Coverage of the required scenarios:

| Requirement                         | Tests |
|-------------------------------------|-------|
| At least 3 backend API tests        | `AuthControllerIntegrationTest`, `CourseControllerIntegrationTest`, `EnrollmentControllerIntegrationTest` (MockMvc) |
| Validation of important form fields | Backend: register / course / enrollment `400` tests · Frontend: `validation.test.js`, `CourseForm.test.jsx`, `LoginPage.test.jsx` |
| Successful and unsuccessful login   | `AuthControllerIntegrationTest`, `AuthServiceTest`, `LoginPage.test.jsx` |
| Course creation and retrieval       | `CourseControllerIntegrationTest`, `CourseServiceTest` |
| Successful enrollment               | `EnrollmentControllerIntegrationTest`, `EnrollmentServiceTest` (+ duplicate / unknown course cases) |
| Microservice communication          | `CourseClientTest` (MockRestServiceServer) |

Detailed test cases and results: [docs/TEST_CASES.md](docs/TEST_CASES.md).

## 9. Screenshots

| | |
|---|---|
| Login validation / failed login | ![](docs/screenshots/03-login-failed.png) |
| Course list with search | ![](docs/screenshots/04-search-courses.png) |
| Enroll success | ![](docs/screenshots/06-enroll-success.png) |
| My Enrollments | ![](docs/screenshots/07-my-enrollments.png) |
| Admin dashboard | ![](docs/screenshots/10-course-added.png) |
| Add course validation | ![](docs/screenshots/09-add-course-validation.png) |

All 12 screenshots are in [docs/screenshots](docs/screenshots).

## 10. Mapping to the evaluation criteria

| Criterion | Where to look |
|-----------|---------------|
| Frontend – UI & navigation, components, forms, routing, API integration | `frontend/src/pages`, `components`, `App.jsx` (React Router), `api/` (Axios) |
| Backend microservices – REST APIs, service separation, JPA, error handling | `backend/*-service`, `common-security/exception/GlobalExceptionHandler.java` |
| Integration – frontend ↔ backend, microservice communication, auth | Vite proxy → API Gateway, `enrollment-service/client/CourseClient.java`, JWT in `common-security` |
| Testing | `backend/*/src/test`, `frontend/src/__tests__`, `docs/TEST_CASES.md` |
| Code quality & documentation | this README, `docs/API.md`, `database/schema.sql` |

## 11. Team responsibilities (suggested split for a team of 4)

| Member   | Responsibility |
|----------|----------------|
| Member 1 | React frontend (`frontend/`) |
| Member 2 | Course Service (`backend/course-service`) |
| Member 3 | Enrollment + Auth services (`backend/enrollment-service`, `backend/auth-service`, `common-security`) |
| Member 4 | Integration (API Gateway), testing and documentation |

## 12. Out of scope
As allowed by the case study's scope control, Kafka, event-driven architecture, Kubernetes, Docker orchestration, service discovery, distributed tracing, payment gateways and email/SMS are not implemented.
