package com.skillconnect.enrollment.service;

import com.skillconnect.common.exception.DuplicateResourceException;
import com.skillconnect.common.exception.ForbiddenOperationException;
import com.skillconnect.common.exception.ResourceNotFoundException;
import com.skillconnect.common.security.AuthenticatedUser;
import com.skillconnect.enrollment.client.CourseClient;
import com.skillconnect.enrollment.client.CourseSummary;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.entity.EnrollmentStatus;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit tests for the enrollment rules, with the Course Service client mocked. */
@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private final AuthenticatedUser student = new AuthenticatedUser(7L, "s@x.com", "Stu", "STUDENT");
    private final AuthenticatedUser admin = new AuthenticatedUser(1L, "a@x.com", "Admin", "ADMIN");
    private final CourseSummary course = new CourseSummary(3L, "React for Beginners", "Frontend", "4 weeks",
            "Vikram Singh", new BigDecimal("8999"));

    @Test
    void enrollSucceedsWhenCourseExistsAndNotYetEnrolled() {
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(7L, 3L)).thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> {
            Enrollment e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        EnrollmentResponse response = enrollmentService.enroll(student, new EnrollmentRequest(3L, null));

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.studentId()).isEqualTo(7L);
        assertThat(response.courseTitle()).isEqualTo("React for Beginners");
        assertThat(response.status()).isEqualTo(EnrollmentStatus.ENROLLED);
        assertThat(response.enrollmentDate()).isNotNull();
    }

    @Test
    void enrollFailsWhenCourseDoesNotExist() {
        when(courseClient.findCourse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.enroll(student, new EnrollmentRequest(99L, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Course not found with id 99");
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenAlreadyEnrolled() {
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(7L, 3L))
                .thenReturn(Optional.of(new Enrollment(7L, 3L)));

        assertThatThrownBy(() -> enrollmentService.enroll(student, new EnrollmentRequest(3L, null)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage(EnrollmentService.ALREADY_ENROLLED);
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void cancelledEnrollmentIsReactivated() {
        Enrollment cancelled = new Enrollment(7L, 3L);
        cancelled.setStatus(EnrollmentStatus.CANCELLED);
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(7L, 3L)).thenReturn(Optional.of(cancelled));
        when(enrollmentRepository.save(cancelled)).thenReturn(cancelled);

        EnrollmentResponse response = enrollmentService.enroll(student, new EnrollmentRequest(3L, null));

        assertThat(response.status()).isEqualTo(EnrollmentStatus.ENROLLED);
    }

    @Test
    void studentCannotEnrollSomeoneElse() {
        assertThatThrownBy(() -> enrollmentService.enroll(student, new EnrollmentRequest(3L, 8L)))
                .isInstanceOf(ForbiddenOperationException.class);
        verifyNoInteractions(courseClient);
    }

    @Test
    void adminCanEnrollAnotherStudent() {
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(8L, 3L)).thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        EnrollmentResponse response = enrollmentService.enroll(admin, new EnrollmentRequest(3L, 8L));

        assertThat(response.studentId()).isEqualTo(8L);
    }

    @Test
    void studentCannotViewOtherStudentsEnrollments() {
        assertThatThrownBy(() -> enrollmentService.getEnrollmentsByStudent(student, 8L))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void myEnrollmentsAreEnrichedWithCourseDetails() {
        when(enrollmentRepository.findByStudentIdOrderByEnrollmentDateDesc(7L))
                .thenReturn(List.of(new Enrollment(7L, 3L), new Enrollment(7L, 404L)));
        when(courseClient.findCourse(3L)).thenReturn(Optional.of(course));
        when(courseClient.findCourse(404L)).thenReturn(Optional.empty());

        List<EnrollmentResponse> result = enrollmentService.getEnrollmentsByStudent(student, 7L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).courseTitle()).isEqualTo("React for Beginners");
        assertThat(result.get(0).courseAvailable()).isTrue();
        assertThat(result.get(1).courseAvailable()).isFalse();
    }
}
