package com.skillconnect.course.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillconnect.common.security.AuthenticatedUser;
import com.skillconnect.common.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API tests for course creation, retrieval, search, update, delete and role checks. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CourseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String studentToken;

    private static final String COURSE_JSON = """
            {
              "title": "Kubernetes Basics",
              "category": "DevOps",
              "description": "Pods, deployments, services and config maps explained with labs.",
              "duration": "3 weeks",
              "trainer": "Sanjay Rao",
              "fee": 7999.50
            }
            """;

    @BeforeEach
    void setUp() {
        adminToken = "Bearer " + jwtService.generateToken(new AuthenticatedUser(1L, "admin@x.com", "Admin", "ADMIN"));
        studentToken = "Bearer " + jwtService.generateToken(new AuthenticatedUser(2L, "stu@x.com", "Stu", "STUDENT"));
    }

    private long createCourse() throws Exception {
        String body = mockMvc.perform(post("/api/courses").header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(COURSE_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    @DisplayName("Admin creates a course and it can be retrieved by id")
    void createAndRetrieveCourse() throws Exception {
        long id = createCourse();

        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Kubernetes Basics"))
                .andExpect(jsonPath("$.category").value("DevOps"))
                .andExpect(jsonPath("$.trainer").value("Sanjay Rao"))
                .andExpect(jsonPath("$.fee").value(7999.50));
    }

    @Test
    @DisplayName("Anyone can list all courses")
    void listCourses() throws Exception {
        createCourse();
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Search by name and by category")
    void searchCourses() throws Exception {
        createCourse();
        mockMvc.perform(get("/api/courses/search").param("keyword", "kubernetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Kubernetes Basics"));

        mockMvc.perform(get("/api/courses/search").param("category", "devops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].category", everyItem(containsStringIgnoringCase("devops"))));
    }

    @Test
    @DisplayName("Unknown course id returns 404")
    void getUnknownCourse() throws Exception {
        mockMvc.perform(get("/api/courses/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found with id 999999"));
    }

    @Test
    @DisplayName("Creating a course without a token returns 401")
    void createWithoutToken() throws Exception {
        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(COURSE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("A STUDENT cannot create a course (403)")
    void studentCannotCreate() throws Exception {
        mockMvc.perform(post("/api/courses").header("Authorization", studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content(COURSE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Invalid course data returns 400 with field errors")
    void createInvalidCourse() throws Exception {
        String invalid = """
                {"title": "", "category": "", "description": "short", "duration": "", "trainer": "", "fee": -5}
                """;
        mockMvc.perform(post("/api/courses").header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.category").value("Category is required"))
                .andExpect(jsonPath("$.fieldErrors.description").exists())
                .andExpect(jsonPath("$.fieldErrors.fee").value("Fee cannot be negative"));
    }

    @Test
    @DisplayName("Admin updates a course")
    void updateCourse() throws Exception {
        long id = createCourse();
        String updated = COURSE_JSON.replace("Kubernetes Basics", "Kubernetes in Depth").replace("7999.50", "9999");

        mockMvc.perform(put("/api/courses/{id}", id).header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Kubernetes in Depth"))
                .andExpect(jsonPath("$.fee").value(9999));
    }

    @Test
    @DisplayName("Admin deletes a course, then it is gone")
    void deleteCourse() throws Exception {
        long id = createCourse();

        mockMvc.perform(delete("/api/courses/{id}", id).header("Authorization", studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/courses/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/courses/{id}", id))
                .andExpect(status().isNotFound());
    }
}
