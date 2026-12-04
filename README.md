# SkillConnect – Course Registration Platform

SkillConnect is a small full-stack application where **students** can browse training courses and register for them, and **administrators** can add, update and delete courses.

It is built as a **React** frontend talking to **Spring Boot microservices** through a **Spring Cloud API Gateway**, with **Spring Data JPA** and **PostgreSQL**, secured with **JWT** authentication.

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

## 4. Running the project

### Prerequisites
- Java 17+, Maven 3.9+
- Node.js 18+ (tested with Node 20)
- PostgreSQL 13+ (or use the `h2` profile below to run without a database)

### Step 1 – Database (PostgreSQL)
```powershell
psql -U postgres -c "CREATE DATABASE skillconnect;"
psql -U postgres -d skillconnect -f database/schema.sql   # optional – services also create the tables
```
The services connect to `jdbc:postgresql://localhost:5432/skillconnect` as `postgres`. Override with environment variables:

| Variable       | Default                                             |
|----------------|-----------------------------------------------------|
| `DB_URL`       | `jdbc:postgresql://localhost:5432/skillconnect`     |
| `DB_USERNAME`  | `postgres`                                          |
| `DB_PASSWORD`  | `postgres`                                          |
| `JWT_SECRET`   | a development secret (set a long random value in production; must be the same for all services) |

### Step 2 – Backend
Build once (also runs all backend tests):
```powershell
cd backend
mvn clean install
```
Start the four services – either with the helper script (opens one window per service):
```powershell
$env:DB_PASSWORD = "your-postgres-password"
.\scripts\start-backend.ps1
```
or manually, each in its own terminal:
```powershell
cd backend/auth-service;       mvn spring-boot:run
cd backend/course-service;     mvn spring-boot:run
cd backend/enrollment-service; mvn spring-boot:run
cd backend/api-gateway;        mvn spring-boot:run
```
**No PostgreSQL?** Use the in-memory H2 profile (data is lost on restart):
```powershell
.\scripts\start-backend.ps1 -SpringProfile h2
# or: mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

### Step 3 – Frontend
```powershell
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**.

### Demo accounts (created automatically on first start)

| Role    | Email                      | Password      |
|---------|----------------------------|---------------|
| Admin   | `admin@skillconnect.com`   | `Admin@123`   |
| Student | `student@skillconnect.com` | `Student@123` |

New users who register are always created as `STUDENT`. Six sample courses are inserted when the courses table is empty.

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
