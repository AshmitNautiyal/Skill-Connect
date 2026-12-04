-- =====================================================================
-- SkillConnect - PostgreSQL database script
-- Creates the three tables used by the microservices and inserts sample data.
--
-- Usage (psql):
--   psql -U postgres -c "CREATE DATABASE skillconnect;"
--   psql -U postgres -d skillconnect -f database/schema.sql
--
-- Note: the services also create/update these tables automatically on start-up
-- (spring.jpa.hibernate.ddl-auto=update) and seed the same demo data if the tables are empty,
-- so running this script is optional.
-- =====================================================================

-- ---------- users (owned by Auth Service) ----------
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL     PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,              -- BCrypt hash
    role        VARCHAR(20)   NOT NULL CHECK (role IN ('STUDENT', 'ADMIN')),
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------- courses (owned by Course Service) ----------
CREATE TABLE IF NOT EXISTS courses (
    id           BIGSERIAL      PRIMARY KEY,
    title        VARCHAR(150)   NOT NULL,
    category     VARCHAR(60)    NOT NULL,
    description  VARCHAR(2000)  NOT NULL,
    duration     VARCHAR(50)    NOT NULL,
    trainer      VARCHAR(100)   NOT NULL,
    fee          NUMERIC(10, 2) NOT NULL CHECK (fee >= 0),
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_courses_category ON courses (LOWER(category));

-- ---------- enrollments (owned by Enrollment Service) ----------
-- student_id / course_id reference rows owned by other services, so there are
-- deliberately no foreign keys (each microservice owns its own data).
CREATE TABLE IF NOT EXISTS enrollments (
    id               BIGSERIAL    PRIMARY KEY,
    student_id       BIGINT       NOT NULL,
    course_id        BIGINT       NOT NULL,
    enrollment_date  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status           VARCHAR(20)  NOT NULL CHECK (status IN ('ENROLLED', 'CANCELLED')),
    CONSTRAINT uk_enrollment_student_course UNIQUE (student_id, course_id)
);
CREATE INDEX IF NOT EXISTS idx_enrollments_student ON enrollments (student_id);

-- ---------- Sample data ----------
-- Demo accounts (passwords are BCrypt hashes):
--   admin@skillconnect.com   / Admin@123    (ADMIN)
--   student@skillconnect.com / Student@123  (STUDENT)
-- The Auth Service creates these accounts automatically on first start if they are missing,
-- with freshly generated hashes, so they are not inserted here.

INSERT INTO courses (title, category, description, duration, trainer, fee)
SELECT * FROM (VALUES
    ('Java Full Stack Development', 'Programming',
     'Core Java, OOP, collections, JDBC and an introduction to building full stack applications.',
     '8 weeks', 'Ravi Kumar', 14999.00),
    ('Spring Boot Microservices', 'Backend',
     'Build REST APIs with Spring Boot, Spring Data JPA, validation and service-to-service communication.',
     '6 weeks', 'Anita Sharma', 12999.00),
    ('React for Beginners', 'Frontend',
     'Components, props, state, hooks, forms, React Router and calling REST APIs with Axios.',
     '4 weeks', 'Vikram Singh', 8999.00),
    ('SQL and Relational Databases', 'Database',
     'Data modelling, normalisation, joins, indexes and transactions using PostgreSQL.',
     '3 weeks', 'Meera Iyer', 5999.00),
    ('Cloud Fundamentals with AWS', 'Cloud',
     'Core AWS services: EC2, S3, RDS, IAM and deploying a simple web application.',
     '5 weeks', 'Arjun Mehta', 10999.00),
    ('Software Testing with JUnit and Mockito', 'Testing',
     'Unit testing, mocking dependencies, integration tests and test-driven development in Java.',
     '2 weeks', 'Priya Nair', 4999.00)
) AS seed(title, category, description, duration, trainer, fee)
WHERE NOT EXISTS (SELECT 1 FROM courses);
