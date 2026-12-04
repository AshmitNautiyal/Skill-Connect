package com.skillconnect.course.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must be at most 60 characters")
        String category,

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
        String description,

        @NotBlank(message = "Duration is required")
        @Size(max = 50, message = "Duration must be at most 50 characters")
        String duration,

        @NotBlank(message = "Trainer is required")
        @Size(max = 100, message = "Trainer name must be at most 100 characters")
        String trainer,

        @NotNull(message = "Fee is required")
        @DecimalMin(value = "0.0", message = "Fee cannot be negative")
        @DecimalMax(value = "99999999.99", message = "Fee is too large")
        @Digits(integer = 8, fraction = 2, message = "Fee can have at most 2 decimal places")
        BigDecimal fee) {
}
