package com.kaoshi.exam.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ExamQuestionRequest(
        @NotNull Long questionId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal score,
        Integer sortOrder
) {
}
