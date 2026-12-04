package com.skillconnect.course.dto;

import com.skillconnect.course.entity.Course;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CourseResponse(Long id,
                             String title,
                             String category,
                             String description,
                             String duration,
                             String trainer,
                             BigDecimal fee,
                             LocalDateTime createdAt,
                             LocalDateTime updatedAt) {

    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getId(), c.getTitle(), c.getCategory(), c.getDescription(), c.getDuration(),
                c.getTrainer(), c.getFee(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
