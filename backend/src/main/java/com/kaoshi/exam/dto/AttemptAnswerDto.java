package com.kaoshi.exam.dto;

import java.math.BigDecimal;
import java.util.List;

public record AttemptAnswerDto(
        Long id,
        Long questionId,
        String questionTitle,
        List<String> selectedAnswers,
        List<String> correctAnswers,
        Boolean correct,
        BigDecimal scoreAwarded,
        BigDecimal maxScore
) {
}
