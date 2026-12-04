package com.skillconnect.course.repository;

import com.skillconnect.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {

    @Query("SELECT DISTINCT c.category FROM Course c ORDER BY c.category")
    List<String> findDistinctCategories();
}
