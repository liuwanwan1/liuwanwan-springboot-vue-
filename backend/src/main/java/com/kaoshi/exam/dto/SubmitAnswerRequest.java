package com.kaoshi.exam.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SubmitAnswerRequest(
        @NotNull Long questionId,
        List<String> selectedAnswers
) {
}
