package com.skillconnect.enrollment.client;

import com.skillconnect.common.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Verifies the REST call from the Enrollment Service to the Course Service. */
class CourseClientTest {

    private static final String BASE = "http://course-service";

    private MockRestServiceServer server;
    private CourseClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        client = new CourseClient(restTemplate, BASE);
    }

    @Test
    void returnsCourseWhenItExists() {
        server.expect(requestTo(BASE + "/api/courses/3"))
                .andRespond(withSuccess("""
                        {"id":3,"title":"React for Beginners","category":"Frontend","description":"ignored",
                         "duration":"4 weeks","trainer":"Vikram Singh","fee":8999.00}
                        """, MediaType.APPLICATION_JSON));

        Optional<CourseSummary> course = client.findCourse(3L);

        assertThat(course).isPresent();
        assertThat(course.get().title()).isEqualTo("React for Beginners");
        server.verify();
    }

    @Test
    void returnsEmptyWhenCourseServiceSays404() {
        server.expect(requestTo(BASE + "/api/courses/99")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.findCourse(99L)).isEmpty();
    }

    @Test
    void throwsServiceUnavailableOnServerError() {
        server.expect(requestTo(BASE + "/api/courses/1")).andRespond(withServerError());

        assertThatThrownBy(() -> client.findCourse(1L)).isInstanceOf(ServiceUnavailableException.class);
    }
}
