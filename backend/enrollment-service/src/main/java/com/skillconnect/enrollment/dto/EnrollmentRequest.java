package com.skillconnect.enrollment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * @param courseId  course to enroll in
 * @param studentId optional - only an ADMIN may enroll another student; students are always enrolled as themselves
 */
public record EnrollmentRequest(
        @NotNull(message = "Course id is required")
        @Positive(message = "Course id must be a positive number")
        Long courseId,

        @Positive(message = "Student id must be a positive number")
        Long studentId) {
}
