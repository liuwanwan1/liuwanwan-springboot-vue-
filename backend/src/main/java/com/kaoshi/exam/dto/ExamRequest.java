package com.kaoshi.exam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ExamRequest(
        @NotBlank String title,
        String description,
        @NotNull @Min(1) Integer durationMinutes,
        @Valid List<ExamQuestionRequest> questions
) {
}
