package com.skillconnect.enrollment.dto;

import com.skillconnect.enrollment.client.CourseSummary;
import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.entity.EnrollmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Enrollment enriched with course details fetched from the Course Service. */
public record EnrollmentResponse(Long id,
                                 Long studentId,
                                 Long courseId,
                                 String courseTitle,
                                 String courseCategory,
                                 String trainer,
                                 String duration,
                                 BigDecimal fee,
                                 LocalDateTime enrollmentDate,
                                 EnrollmentStatus status,
                                 boolean courseAvailable) {

    public static EnrollmentResponse from(Enrollment e, CourseSummary course) {
        if (course == null) {
            return new EnrollmentResponse(e.getId(), e.getStudentId(), e.getCourseId(), "Course details unavailable",
                    null, null, null, null, e.getEnrollmentDate(), e.getStatus(), false);
        }
        return new EnrollmentResponse(e.getId(), e.getStudentId(), e.getCourseId(), course.title(), course.category(),
                course.trainer(), course.duration(), course.fee(), e.getEnrollmentDate(), e.getStatus(), true);
    }
}
