package com.skillconnect.enrollment.service;

import com.skillconnect.common.exception.BadRequestException;
import com.skillconnect.common.exception.DuplicateResourceException;
import com.skillconnect.common.exception.ForbiddenOperationException;
import com.skillconnect.common.exception.ResourceNotFoundException;
import com.skillconnect.common.exception.ServiceUnavailableException;
import com.skillconnect.common.security.AuthenticatedUser;
import com.skillconnect.enrollment.client.CourseClient;
import com.skillconnect.enrollment.client.CourseSummary;
import com.skillconnect.enrollment.dto.EnrollmentCheckResponse;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.entity.EnrollmentStatus;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EnrollmentService {

    static final String ALREADY_ENROLLED = "You are already enrolled in this course";

    private final EnrollmentRepository enrollmentRepository;
    private final CourseClient courseClient;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseClient courseClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseClient = courseClient;
    }

    /**
     * Enrolls a student in a course after verifying with the Course Service that the course exists
     * and checking that the student is not already enrolled.
     */
    @Transactional
    public EnrollmentResponse enroll(AuthenticatedUser user, EnrollmentRequest request) {
        Long studentId = resolveStudentId(user, request.studentId());
        Long courseId = request.courseId();

        CourseSummary course = courseClient.findCourse(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

        Optional<Enrollment> existing = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        Enrollment enrollment;
        if (existing.isPresent()) {
            enrollment = existing.get();
            if (enrollment.getStatus() == EnrollmentStatus.ENROLLED) {
                throw new DuplicateResourceException(ALREADY_ENROLLED);
            }
            // Re-activate a previously cancelled enrollment
            enrollment.setStatus(EnrollmentStatus.ENROLLED);
            enrollment.setEnrollmentDate(LocalDateTime.now());
        } else {
            enrollment = new Enrollment(studentId, courseId);
        }
        return EnrollmentResponse.from(enrollmentRepository.save(enrollment), course);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByStudent(AuthenticatedUser user, Long studentId) {
        ensureOwnerOrAdmin(user, studentId);
        return enrich(enrollmentRepository.findByStudentIdOrderByEnrollmentDateDesc(studentId));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrich(enrollmentRepository.findAllByOrderByEnrollmentDateDesc());
    }

    @Transactional(readOnly = true)
    public EnrollmentCheckResponse checkEnrollment(AuthenticatedUser user, Long studentId, Long courseId) {
        Long target = studentId != null ? studentId : user.id();
        ensureOwnerOrAdmin(user, target);
        boolean enrolled = enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(target, courseId,
                EnrollmentStatus.ENROLLED);
        return new EnrollmentCheckResponse(target, courseId, enrolled);
    }

    @Transactional
    public EnrollmentResponse cancel(AuthenticatedUser user, Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id " + enrollmentId));
        ensureOwnerOrAdmin(user, enrollment.getStudentId());
        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED) {
            throw new BadRequestException("This enrollment is already cancelled");
        }
        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return EnrollmentResponse.from(enrollmentRepository.save(enrollment), findCourseQuietly(enrollment.getCourseId()));
    }

    private Long resolveStudentId(AuthenticatedUser user, Long requestedStudentId) {
        if (requestedStudentId == null || requestedStudentId.equals(user.id())) {
            return user.id();
        }
        if (!user.isAdmin()) {
            throw new ForbiddenOperationException("You can only enroll yourself in a course");
        }
        return requestedStudentId;
    }

    private void ensureOwnerOrAdmin(AuthenticatedUser user, Long studentId) {
        if (!user.isAdmin() && !user.id().equals(studentId)) {
            throw new ForbiddenOperationException("You can only access your own enrollments");
        }
    }

    /** Adds course details to each enrollment, calling the Course Service once per distinct course. */
    private List<EnrollmentResponse> enrich(List<Enrollment> enrollments) {
        Map<Long, CourseSummary> cache = new HashMap<>();
        return enrollments.stream()
                .map(e -> EnrollmentResponse.from(e,
                        cache.computeIfAbsent(e.getCourseId(), this::findCourseQuietly)))
                .toList();
    }

    /** For read operations a missing / unreachable course should not break the whole list. */
    private CourseSummary findCourseQuietly(Long courseId) {
        try {
            return courseClient.findCourse(courseId).orElse(null);
        } catch (ServiceUnavailableException ex) {
            return null;
        }
    }
}
