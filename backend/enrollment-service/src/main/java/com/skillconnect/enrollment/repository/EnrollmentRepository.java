package com.skillconnect.enrollment.repository;

import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.entity.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentIdOrderByEnrollmentDateDesc(Long studentId);

    List<Enrollment> findAllByOrderByEnrollmentDateDesc();

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, EnrollmentStatus status);
}
