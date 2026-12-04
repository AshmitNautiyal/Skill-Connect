package com.skillconnect.course.service;

import com.skillconnect.common.exception.ResourceNotFoundException;
import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.entity.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private final CourseRequest request = new CourseRequest("  Angular Essentials ", "Frontend",
            "Components, services, routing and forms in Angular.", "4 weeks", "Neha Gupta", new BigDecimal("6999"));

    @Test
    void createCourseTrimsAndSaves() {
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(5L);
            return c;
        });

        CourseResponse response = courseService.createCourse(request);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.title()).isEqualTo("Angular Essentials");
        assertThat(response.fee()).isEqualByComparingTo("6999");
    }

    @Test
    void getCourseByIdThrowsWhenMissing() {
        when(courseRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void updateMissingCourseDoesNotSave() {
        when(courseRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.updateCourse(9L, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(courseRepository, never()).saveAndFlush(any());
    }

    @Test
    void deleteExistingCourse() {
        Course course = new Course("T", "C", "Description here", "1 week", "X", BigDecimal.ONE);
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course));

        courseService.deleteCourse(3L);

        verify(courseRepository).delete(course);
    }
}
