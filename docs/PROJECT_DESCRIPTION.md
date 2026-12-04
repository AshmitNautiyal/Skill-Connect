# SkillConnect – Project Description

## Summary
SkillConnect is a web-based course registration platform. Students can browse available training courses and register for them, and administrators can add, update and delete courses. The application has a React frontend and Spring Boot microservices behind an API Gateway, uses Spring Data JPA with PostgreSQL for storage, and is secured with JWT authentication.

## Problem statement
Training teams need a simple way to publish their courses and let learners sign up, and learners need one place to find courses and keep track of what they have registered for. SkillConnect gives students a searchable course catalogue and self-service enrollment, and gives administrators a dashboard to manage the catalogue.

## Objectives
- Build a working full-stack application using React and Spring Boot microservices.
- Design and consume clear REST APIs.
- Split the backend into separate services, each owning its own data.
- Show communication between microservices (Enrollment Service → Course Service).
- Persist data with Spring Data JPA and a relational database.
- Add authentication and role-based authorization (Student / Admin).
- Validate input on both the client and the server, and show clear success and error messages.
- Test the backend APIs and the frontend forms automatically.

## Users and features

| Student | Administrator |
|---------|---------------|
| Register and log in | Log in |
| View all available courses | Admin dashboard with course, category, enrollment and student counts |
| Search courses by name and filter by category | Add a course |
| View course details (trainer, duration, fee, description) | Update a course |
| Enroll in a course (duplicates are prevented) | Delete a course |
| View "My Enrollments" and cancel an enrollment | View all courses and how many students are in each |

## Architecture

```
React frontend (5173)
        │  REST / JSON over HTTP
        ▼
API Gateway – Spring Cloud Gateway (8080)
   ├── Auth Service (8081)        → users table
   ├── Course Service (8082)      → courses table
   └── Enrollment Service (8083)  → enrollments table
              └─ REST call (RestTemplate) → Course Service: "does this course exist?"
                                   │
                              PostgreSQL
```

| Module | Responsibility |
|--------|----------------|
| **Auth Service** | Registration, login, BCrypt password hashing, issuing JWTs, user profile |
| **Course Service** | Course CRUD and search by name and category; write operations are admin-only |
| **Enrollment Service** | Enrolling students, checking for duplicates, listing a student's enrollments, cancelling; checks that the course exists through the Course Service |
| **API Gateway** | Single entry point that routes `/api/auth`, `/api/courses` and `/api/enrollments` to the right service and handles CORS |
| **common-security** | Shared JWT validation filter, JSON error responses and exception handling used by all services |
| **React frontend** | Pages for login, registration, the course list, course details, My Enrollments, the admin dashboard and the add/edit course form; uses React Router, Context and Axios |

## Technology stack
- **Frontend:** React 18, React Router 6, Axios, Vite, CSS
- **Backend:** Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Bean Validation, Spring Security
- **Gateway:** Spring Cloud Gateway
- **Security:** JWT (HS256), BCrypt, role-based access (`STUDENT`, `ADMIN`)
- **Database:** PostgreSQL (H2 in-memory for tests and quick demos)
- **Testing:** JUnit 5, Mockito, Spring MockMvc, MockRestServiceServer, Vitest, React Testing Library
- **Tools:** Maven, npm, Git

## Database design

| Table | Key columns |
|-------|-------------|
| `users` | id, name, email (unique), password (hash), role, created_at |
| `courses` | id, title, category, description, duration, trainer, fee, created_at, updated_at |
| `enrollments` | id, student_id, course_id, enrollment_date, status (`ENROLLED` / `CANCELLED`); unique (student_id, course_id) |

## Testing and results
- **Backend:** 50 automated tests, all passing. They cover registration and login (successful and unsuccessful), field validation, course creation and retrieval, search, role checks, successful and duplicate enrollment, enrolling in a course that doesn't exist, and the REST call to the Course Service.
- **Frontend:** 17 automated tests, all passing. They cover validation of the login, registration and course forms, and the login page's success and failure behaviour.
- **Manual end-to-end:** both the student and admin flows were run in a browser with all services up. See [TEST_CASES.md](TEST_CASES.md) and the [screenshots](screenshots).

## Outcome
SkillConnect shows a working full-stack application built as **React → REST APIs → Spring Boot microservices → Spring Data JPA → PostgreSQL**, with authentication, communication between services, validation and automated tests. It is easy to run and demonstrate locally.

## Possible future enhancements
- Service discovery (Eureka) and centralised configuration
- Pagination and sorting on the course list
- Email notifications on enrollment
- Course capacity limits and waitlists
- Docker Compose setup for one-command start-up
