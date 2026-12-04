package com.skillconnect.enrollment.controller;

import com.skillconnect.common.security.AuthenticatedUser;
import com.skillconnect.common.security.JwtService;
import com.skillconnect.enrollment.client.CourseClient;
import com.skillconnect.enrollment.client.CourseSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API tests for enrollment, with the Course Service replaced by a mock. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EnrollmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private CourseClient courseClient;

    private String studentToken;
    private String otherStudentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        studentToken = bearer(new AuthenticatedUser(7L, "s@x.com", "Stu", "STUDENT"));
        otherStudentToken = bearer(new AuthenticatedUser(8L, "o@x.com", "Other", "STUDENT"));
        adminToken = bearer(new AuthenticatedUser(1L, "a@x.com", "Admin", "ADMIN"));
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(
                new CourseSummary(3L, "React for Beginners", "Frontend", "4 weeks", "Vikram Singh", new BigDecimal("8999"))));
        when(courseClient.findCourse(99L)).thenReturn(Optional.empty());
    }

    private String bearer(AuthenticatedUser user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    private void enroll(String token, long courseId, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/enrollments").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"courseId\": " + courseId + "}"))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    @DisplayName("Successful enrollment returns 201 with course details")
    void enrollSuccess() throws Exception {
        mockMvc.perform(post("/api/enrollments").header("Authorization", studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"courseId\": 3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(7))
                .andExpect(jsonPath("$.courseId").value(3))
                .andExpect(jsonPath("$.courseTitle").value("React for Beginners"))
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.enrollmentDate").exists());
    }

    @Test
    @DisplayName("Enrolling twice in the same course returns 409")
    void duplicateEnrollment() throws Exception {
        enroll(studentToken, 3, 201);
        mockMvc.perform(post("/api/enrollments").header("Authorization", studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"courseId\": 3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You are already enrolled in this course"));
    }

    @Test
    @DisplayName("Enrolling in a non-existent course returns 404")
    void enrollUnknownCourse() throws Exception {
        enroll(studentToken, 99, 404);
    }

    @Test
    @DisplayName("Missing courseId returns 400")
    void enrollValidation() throws Exception {
        mockMvc.perform(post("/api/enrollments").header("Authorization", studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.courseId").value("Course id is required"));
    }

    @Test
    @DisplayName("Enrolling without a token returns 401")
    void enrollWithoutToken() throws Exception {
        mockMvc.perform(post("/api/enrollments").contentType(MediaType.APPLICATION_JSON).content("{\"courseId\": 3}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Student sees own enrollments; check endpoint reflects status")
    void myEnrollmentsAndCheck() throws Exception {
        mockMvc.perform(get("/api/enrollments/check").param("courseId", "3").header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(false));

        enroll(studentToken, 3, 201);

        mockMvc.perform(get("/api/enrollments/student/7").header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].courseTitle").value("React for Beginners"));
        mockMvc.perform(get("/api/enrollments/me").header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/enrollments/check").param("courseId", "3").header("Authorization", studentToken))
                .andExpect(jsonPath("$.enrolled").value(true));
    }

    @Test
    @DisplayName("A student cannot read another student's enrollments (403); admin can")
    void enrollmentPrivacy() throws Exception {
        enroll(studentToken, 3, 201);

        mockMvc.perform(get("/api/enrollments/student/7").header("Authorization", otherStudentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/enrollments/student/7").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/enrollments").header("Authorization", studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/enrollments").header("Authorization", adminToken))
                .andExpect(status().isOk());
    }
}
