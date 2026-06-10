package com.kaoshi.exam.dto;

import java.math.BigDecimal;

public record ExamQuestionDto(
        Long id,
        Long questionId,
        BigDecimal score,
        Integer sortOrder,
        QuestionDto question
) {
}
