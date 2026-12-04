# SkillConnect – REST API Reference

All endpoints are called through the **API Gateway** at `http://localhost:8080`.
The gateway forwards each path prefix to the owning microservice:

| Prefix               | Service            | Direct port |
|----------------------|--------------------|-------------|
| `/api/auth/**`       | Auth Service       | 8081        |
| `/api/courses/**`    | Course Service     | 8082        |
| `/api/enrollments/**`| Enrollment Service | 8083        |

**Authentication:** send the JWT returned by login/register as `Authorization: Bearer <token>`.

**Error format** (all services):

```json
{
  "timestamp": "2026-12-04T10:15:30.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed. Please correct the highlighted fields.",
  "path": "/api/courses",
  "fieldErrors": { "title": "Title is required" }
}
```

---

## 1. Auth Service (`/api/auth`)

| Method | Endpoint              | Access  | Description                               | Success |
|--------|-----------------------|---------|-------------------------------------------|---------|
| POST   | `/api/auth/register`  | Public  | Register a new **STUDENT** account        | 201     |
| POST   | `/api/auth/login`     | Public  | Log in, returns a JWT                     | 200     |
| GET    | `/api/auth/me`        | Any user| Profile of the logged-in user             | 200     |
| GET    | `/api/auth/users`     | ADMIN   | List all users                            | 200     |

**Register request**
```json
{ "name": "Asha Verma", "email": "asha@example.com", "password": "secret123" }
```
Rules: name 2–100 chars; valid email; password 6–64 chars with at least one letter and one number.

**Login request**
```json
{ "email": "student@skillconnect.com", "password": "Student@123" }
```

**Register / Login response**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInMs": 86400000,
  "user": { "id": 2, "name": "Demo Student", "email": "student@skillconnect.com", "role": "STUDENT", "createdAt": "..." }
}
```

Errors: `400` validation, `409` email already registered, `401` invalid email or password.

---

## 2. Course Service (`/api/courses`)

| Method | Endpoint                                      | Access | Description                        | Success |
|--------|-----------------------------------------------|--------|------------------------------------|---------|
| GET    | `/api/courses`                                | Public | Get all courses                    | 200     |
| GET    | `/api/courses/{id}`                           | Public | Get course by ID                   | 200     |
| GET    | `/api/courses/search?keyword=java&category=Programming` | Public | Search by name and/or category (both optional, case-insensitive) | 200 |
| GET    | `/api/courses/categories`                     | Public | Distinct list of categories        | 200     |
| POST   | `/api/courses`                                | ADMIN  | Add course                         | 201     |
| PUT    | `/api/courses/{id}`                           | ADMIN  | Update course                      | 200     |
| DELETE | `/api/courses/{id}`                           | ADMIN  | Delete course                      | 204     |

**Course request (POST / PUT)**
```json
{
  "title": "Spring Boot Microservices",
  "category": "Backend",
  "description": "Build REST APIs with Spring Boot and Spring Data JPA.",
  "duration": "6 weeks",
  "trainer": "Anita Sharma",
  "fee": 12999.00
}
```
Rules: title 3–150; category ≤ 60; description 10–2000; duration ≤ 50; trainer ≤ 100; fee ≥ 0 with max 2 decimals (all required).

**Course response**
```json
{
  "id": 2, "title": "Spring Boot Microservices", "category": "Backend",
  "description": "...", "duration": "6 weeks", "trainer": "Anita Sharma", "fee": 12999.00,
  "createdAt": "2026-12-04T10:00:00", "updatedAt": "2026-12-04T10:00:00"
}
```

Errors: `400` validation, `401` no/invalid token (write operations), `403` not an ADMIN, `404` course not found.

---

## 3. Enrollment Service (`/api/enrollments`)

| Method | Endpoint                                   | Access              | Description                                   | Success |
|--------|--------------------------------------------|---------------------|-----------------------------------------------|---------|
| POST   | `/api/enrollments`                         | Logged-in user      | Enroll the current student in a course        | 201     |
| GET    | `/api/enrollments/student/{studentId}`     | Owner or ADMIN      | Get enrollments of a student ("My Enrollments") | 200   |
| GET    | `/api/enrollments/me`                      | Logged-in user      | Shortcut for the current user's enrollments   | 200     |
| GET    | `/api/enrollments/check?courseId=3`        | Owner or ADMIN      | Is the student already enrolled in a course?  | 200     |
| PUT    | `/api/enrollments/{id}/cancel`             | Owner or ADMIN      | Cancel an enrollment                          | 200     |
| GET    | `/api/enrollments`                         | ADMIN               | All enrollments                               | 200     |

**Enroll request**
```json
{ "courseId": 3 }
```
(An ADMIN may add `"studentId": 5` to enroll another student; students are always enrolled as themselves.)

**How enrollment works (inter-service communication)**
1. The student ID is taken from the JWT.
2. The Enrollment Service calls the Course Service `GET /api/courses/{courseId}` using **RestTemplate** to verify the course exists → `404` if it does not, `503` if the Course Service is down.
3. If the student already has an active enrollment for that course → `409 "You are already enrolled in this course"`.
4. A previously *cancelled* enrollment is re-activated; otherwise a new row is saved with status `ENROLLED`.

**Enrollment response**
```json
{
  "id": 1, "studentId": 2, "courseId": 3,
  "courseTitle": "React for Beginners", "courseCategory": "Frontend",
  "trainer": "Vikram Singh", "duration": "4 weeks", "fee": 8999.00,
  "enrollmentDate": "2026-12-04T10:20:00", "status": "ENROLLED", "courseAvailable": true
}
```

**Check response**
```json
{ "studentId": 2, "courseId": 3, "enrolled": true }
```

---

## Quick test with curl (through the gateway)

```bash
# Login as admin and keep the token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@skillconnect.com","password":"Admin@123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

# Add a course
curl -X POST http://localhost:8080/api/courses -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Docker Basics","category":"DevOps","description":"Images, containers and compose.","duration":"2 weeks","trainer":"Sanjay Rao","fee":2999}'

# Search
curl "http://localhost:8080/api/courses/search?keyword=docker"
```
