# SkillConnect – Test Cases and Results

Test run date: 4 Dec 2026 · Java 17.0.7 · Maven 3.9.9 · Node 20.17.0

| Suite | Command | Result |
|-------|---------|--------|
| Backend (JUnit 5 + Mockito + MockMvc, H2) | `cd backend && mvn clean install` | **50 tests, 0 failures – BUILD SUCCESS** |
| Frontend (Vitest + React Testing Library) | `cd frontend && npm test` | **17 tests, 0 failures** |
| Manual end-to-end (browser + curl through the API Gateway) | see section 3 | **All passed** |

## 1. Backend automated tests

| Test class | Type | Tests | Result |
|------------|------|-------|--------|
| `common-security` · `JwtServiceTest` | Unit | 4 | Pass |
| `auth-service` · `AuthControllerIntegrationTest` | API (MockMvc) | 9 | Pass |
| `auth-service` · `AuthServiceTest` | Unit (Mockito) | 5 | Pass |
| `course-service` · `CourseControllerIntegrationTest` | API (MockMvc) | 9 | Pass |
| `course-service` · `CourseServiceTest` | Unit (Mockito) | 4 | Pass |
| `enrollment-service` · `EnrollmentControllerIntegrationTest` | API (MockMvc, Course Service mocked) | 7 | Pass |
| `enrollment-service` · `EnrollmentServiceTest` | Unit (Mockito) | 8 | Pass |
| `enrollment-service` · `CourseClientTest` | Inter-service REST (MockRestServiceServer) | 3 | Pass |
| `api-gateway` · `ApiGatewayApplicationTests` | Context / routes | 1 | Pass |
| **Total** | | **50** | **Pass** |

### Key backend test cases

| ID | Scenario | Input | Expected | Result |
|----|----------|-------|----------|--------|
| B-01 | Register with valid data | name, email, password `secret123` | 201, JWT returned, role `STUDENT`, no password in response | Pass |
| B-02 | Register with invalid fields | name `A`, email `not-an-email`, password `abc` | 400 with `fieldErrors` for name, email, password | Pass |
| B-03 | Register duplicate email | same email twice | 409 "An account with this email already exists" | Pass |
| B-04 | Successful login | correct email (any case) + password | 200 with JWT | Pass |
| B-05 | Unsuccessful login – wrong password | wrong password | 401 "Invalid email or password" | Pass |
| B-06 | Unsuccessful login – unknown email | unknown email | 401 | Pass |
| B-07 | `/api/auth/me` without / with token | – | 401 / 200 | Pass |
| B-08 | Admin creates course, then retrieves it | valid course JSON | 201, then GET by id returns same data | Pass |
| B-09 | Course validation | blank fields, fee `-5` | 400 with field errors | Pass |
| B-10 | Student tries to create / delete course | STUDENT token | 403 | Pass |
| B-11 | Create course without token | – | 401 | Pass |
| B-12 | Search by name and by category | `keyword=kubernetes`, `category=devops` | matching courses only | Pass |
| B-13 | Update and delete course | ADMIN token | 200, 204, then GET → 404 | Pass |
| B-14 | Successful enrollment | `{"courseId": 3}` | 201, status `ENROLLED`, course title included | Pass |
| B-15 | Duplicate enrollment | same course twice | 409 "You are already enrolled in this course" | Pass |
| B-16 | Enroll in non-existent course | `{"courseId": 99}` | 404 (verified via Course Service) | Pass |
| B-17 | Enroll without courseId | `{}` | 400 "Course id is required" | Pass |
| B-18 | Student reads another student's enrollments | other student's id | 403; ADMIN gets 200 | Pass |
| B-19 | Cancelled enrollment is re-activated on re-enroll | – | status back to `ENROLLED` | Pass |
| B-20 | Course Service down / 500 | – | `ServiceUnavailableException` (503) | Pass |
| B-21 | Tampered or expired JWT | – | rejected | Pass |

## 2. Frontend automated tests

| Test file | Tests | Covers | Result |
|-----------|-------|--------|--------|
| `validation.test.js` | 11 | Login, register and course form rules (required fields, email format, password strength, matching passwords, fee rules, description length) | Pass |
| `LoginPage.test.jsx` | 3 | Empty-form validation (no API call), successful login → redirect + token stored, failed login → server error message shown | Pass |
| `CourseForm.test.jsx` | 3 | Required-field errors block submit, trimmed values + numeric fee submitted, edit mode pre-fills values | Pass |

## 3. Manual end-to-end tests (all services running, frontend at http://localhost:5173)

| ID | Flow step | Expected | Result | Screenshot |
|----|-----------|----------|--------|------------|
| M-01 | Register with invalid data | Inline field errors | Pass | `screenshots/01-register-validation.png` |
| M-02 | Register new student | Logged in, redirected to courses | Pass | `screenshots/02-course-list-after-register.png` |
| M-03 | Login with wrong password | Error "Invalid email or password" | Pass | `screenshots/03-login-failed.png` |
| M-04 | Search courses by name | Only matching courses listed | Pass | `screenshots/04-search-courses.png` |
| M-05 | View course details | Title, description, trainer, duration, fee | Pass | `screenshots/05-course-details.png` |
| M-06 | Enroll | Success message, button becomes "Already Enrolled" | Pass | `screenshots/06-enroll-success.png` |
| M-07 | My Enrollments | Enrolled courses with date and status | Pass | `screenshots/07-my-enrollments.png` |
| M-08 | Admin login → dashboard | Course table + stats | Pass | `screenshots/08-admin-dashboard.png` |
| M-09 | Add course with empty form | Field errors, nothing saved | Pass | `screenshots/09-add-course-validation.png` |
| M-10 | Add course | Success message, course in table | Pass | `screenshots/10-course-added.png` |
| M-11 | Update course | Form pre-filled, saved | Pass | `screenshots/11-update-course.png` |
| M-12 | Delete course | Confirmation, success message, removed from table | Pass | `screenshots/12-course-deleted.png` |
| M-13 | Duplicate enrollment via API (curl through gateway) | 409 | Pass | – |
| M-14 | Enroll in course id 999 via API | 404 | Pass | – |
| M-15 | Student POST /api/courses via API | 403 | Pass | – |
| M-16 | CORS preflight from http://localhost:5173 to gateway | 200 | Pass | – |

The manual run used the `h2` profile; the same code runs on PostgreSQL with the default profile.
