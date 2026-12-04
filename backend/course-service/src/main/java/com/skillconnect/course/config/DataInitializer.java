package com.skillconnect.course.config;

import com.skillconnect.course.entity.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Inserts a few sample courses when the courses table is empty. */
@Component
@ConditionalOnProperty(name = "skillconnect.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CourseRepository courseRepository;

    public DataInitializer(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() > 0) {
            return;
        }
        List<Course> courses = List.of(
                new Course("Java Full Stack Development", "Programming",
                        "Core Java, OOP, collections, JDBC and an introduction to building full stack applications.",
                        "8 weeks", "Ravi Kumar", new BigDecimal("14999.00")),
                new Course("Spring Boot Microservices", "Backend",
                        "Build REST APIs with Spring Boot, Spring Data JPA, validation and service-to-service communication.",
                        "6 weeks", "Anita Sharma", new BigDecimal("12999.00")),
                new Course("React for Beginners", "Frontend",
                        "Components, props, state, hooks, forms, React Router and calling REST APIs with Axios.",
                        "4 weeks", "Vikram Singh", new BigDecimal("8999.00")),
                new Course("SQL and Relational Databases", "Database",
                        "Data modelling, normalisation, joins, indexes and transactions using PostgreSQL.",
                        "3 weeks", "Meera Iyer", new BigDecimal("5999.00")),
                new Course("Cloud Fundamentals with AWS", "Cloud",
                        "Core AWS services: EC2, S3, RDS, IAM and deploying a simple web application.",
                        "5 weeks", "Arjun Mehta", new BigDecimal("10999.00")),
                new Course("Software Testing with JUnit and Mockito", "Testing",
                        "Unit testing, mocking dependencies, integration tests and test-driven development in Java.",
                        "2 weeks", "Priya Nair", new BigDecimal("4999.00")));
        courseRepository.saveAll(courses);
        log.info("Seeded {} sample courses", courses.size());
    }
}
