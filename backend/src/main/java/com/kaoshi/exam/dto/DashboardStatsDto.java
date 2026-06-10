package com.kaoshi.exam.dto;

import java.math.BigDecimal;

public record DashboardStatsDto(
        long users,
        long students,
        long questions,
        long exams,
        long publishedExams,
        long attempts,
        long submittedAttempts,
        BigDecimal averageScore
) {
}
