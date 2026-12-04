package com.skillconnect.enrollment.client;

import com.skillconnect.common.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Synchronous REST call from the Enrollment Service to the Course Service (inter-service communication).
 */
@Component
public class CourseClient {

    private static final Logger log = LoggerFactory.getLogger(CourseClient.class);

    private final RestTemplate restTemplate;
    private final String courseServiceUrl;

    public CourseClient(RestTemplate restTemplate,
                        @Value("${services.course-service.url}") String courseServiceUrl) {
        this.restTemplate = restTemplate;
        this.courseServiceUrl = courseServiceUrl;
    }

    /**
     * @return the course, or empty if the Course Service answers 404
     * @throws ServiceUnavailableException if the Course Service cannot be reached
     */
    public Optional<CourseSummary> findCourse(Long courseId) {
        try {
            return Optional.ofNullable(
                    restTemplate.getForObject(courseServiceUrl + "/api/courses/{id}", CourseSummary.class, courseId));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            log.warn("Course Service call failed for course {}: {}", courseId, ex.getMessage());
            throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
        }
    }
}
