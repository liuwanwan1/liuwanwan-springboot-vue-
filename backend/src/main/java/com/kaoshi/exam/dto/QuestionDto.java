package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.QuestionType;

import java.time.Instant;
import java.util.List;

public record QuestionDto(
        Long id,
        String title,
        QuestionType type,
        List<String> options,
        List<String> correctAnswers,
        String explanation,
        String category,
        Instant createdAt,
        Instant updatedAt
) {
}
