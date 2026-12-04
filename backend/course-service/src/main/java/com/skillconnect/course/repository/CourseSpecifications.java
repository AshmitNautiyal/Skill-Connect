package com.skillconnect.course.repository;

import com.skillconnect.course.entity.Course;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/** Small, composable filters used by the course search endpoint. */
public final class CourseSpecifications {

    private CourseSpecifications() {
    }

    public static Specification<Course> all() {
        return (root, query, cb) -> cb.conjunction();
    }

    /** Case-insensitive "title contains keyword". */
    public static Specification<Course> titleContains(String keyword) {
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern);
    }

    /** Case-insensitive exact category match. */
    public static Specification<Course> categoryEquals(String category) {
        String value = category.trim().toLowerCase(Locale.ROOT);
        return (root, query, cb) -> cb.equal(cb.lower(root.get("category")), value);
    }
}
