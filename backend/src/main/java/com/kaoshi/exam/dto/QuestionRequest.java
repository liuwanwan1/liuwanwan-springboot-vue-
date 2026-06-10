package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuestionRequest(
        @NotBlank String title,
        @NotNull QuestionType type,
        List<String> options,
        List<String> correctAnswers,
        String explanation,
        String category
) {
}
