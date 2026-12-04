package com.skillconnect.course.service;

import com.skillconnect.common.exception.ResourceNotFoundException;
import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.entity.Course;
import com.skillconnect.course.repository.CourseRepository;
import com.skillconnect.course.repository.CourseSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll(Sort.by("id")).stream().map(CourseResponse::from).toList();
    }

    public CourseResponse getCourseById(Long id) {
        return CourseResponse.from(findCourse(id));
    }

    /** Search by (part of) the course name and/or by category. Blank filters are ignored. */
    public List<CourseResponse> searchCourses(String keyword, String category) {
        Specification<Course> spec = CourseSpecifications.all();
        if (StringUtils.hasText(keyword)) {
            spec = spec.and(CourseSpecifications.titleContains(keyword));
        }
        if (StringUtils.hasText(category)) {
            spec = spec.and(CourseSpecifications.categoryEquals(category));
        }
        return courseRepository.findAll(spec, Sort.by("title")).stream().map(CourseResponse::from).toList();
    }

    public List<String> getCategories() {
        return courseRepository.findDistinctCategories();
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        Course course = new Course(request.title().trim(), request.category().trim(), request.description().trim(),
                request.duration().trim(), request.trainer().trim(), request.fee());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourse(id);
        course.setTitle(request.title().trim());
        course.setCategory(request.category().trim());
        course.setDescription(request.description().trim());
        course.setDuration(request.duration().trim());
        course.setTrainer(request.trainer().trim());
        course.setFee(request.fee());
        return CourseResponse.from(courseRepository.saveAndFlush(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        courseRepository.delete(findCourse(id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
    }
}
