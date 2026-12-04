package com.skillconnect.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single entry point for the frontend. Routes are configured in application.yml:
 * /api/auth/** -> Auth Service, /api/courses/** -> Course Service, /api/enrollments/** -> Enrollment Service.
 * JWT validation happens inside each service, so the gateway only routes and handles CORS.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
