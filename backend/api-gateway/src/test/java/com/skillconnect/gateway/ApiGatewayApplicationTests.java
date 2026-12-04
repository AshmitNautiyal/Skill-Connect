package com.skillconnect.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void allServiceRoutesAreConfigured() {
        List<String> routeIds = routeLocator.getRoutes().map(Route::getId).collectList().block();
        assertThat(routeIds).containsExactlyInAnyOrder("auth-service", "course-service", "enrollment-service");
    }
}
