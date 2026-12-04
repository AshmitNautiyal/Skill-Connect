package com.skillconnect.enrollment.controller;

import com.skillconnect.common.security.AuthenticatedUser;
import com.skillconnect.enrollment.dto.EnrollmentCheckResponse;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(@AuthenticationPrincipal AuthenticatedUser user,
                                                     @Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(user, request));
    }

    @GetMapping("/student/{studentId}")
    public List<EnrollmentResponse> getByStudent(@AuthenticationPrincipal AuthenticatedUser user,
                                                 @PathVariable Long studentId) {
        return enrollmentService.getEnrollmentsByStudent(user, studentId);
    }

    @GetMapping("/me")
    public List<EnrollmentResponse> myEnrollments(@AuthenticationPrincipal AuthenticatedUser user) {
        return enrollmentService.getEnrollmentsByStudent(user, user.id());
    }

    @GetMapping("/check")
    public EnrollmentCheckResponse check(@AuthenticationPrincipal AuthenticatedUser user,
                                         @RequestParam Long courseId,
                                         @RequestParam(required = false) Long studentId) {
        return enrollmentService.checkEnrollment(user, studentId, courseId);
    }

    @PutMapping("/{id}/cancel")
    public EnrollmentResponse cancel(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return enrollmentService.cancel(user, id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EnrollmentResponse> getAll() {
        return enrollmentService.getAllEnrollments();
    }
}
