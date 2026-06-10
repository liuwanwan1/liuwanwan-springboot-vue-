package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.AttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AttemptDto(
        Long id,
        Long examId,
        String examTitle,
        UserDto student,
        AttemptStatus status,
        BigDecimal totalScore,
        BigDecimal maxScore,
        Instant startedAt,
        Instant submittedAt,
        ExamDto exam,
        List<AttemptAnswerDto> answers
) {
}
