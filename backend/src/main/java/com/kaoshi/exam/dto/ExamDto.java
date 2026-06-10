package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.ExamStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ExamDto(
        Long id,
        String title,
        String description,
        Integer durationMinutes,
        ExamStatus status,
        Integer questionCount,
        BigDecimal totalScore,
        List<ExamQuestionDto> questions,
        Instant createdAt,
        Instant updatedAt
) {
}
