package com.skillconnect.enrollment.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** The subset of the Course Service response that the Enrollment Service needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CourseSummary(Long id, String title, String category, String duration, String trainer, BigDecimal fee) {
}
