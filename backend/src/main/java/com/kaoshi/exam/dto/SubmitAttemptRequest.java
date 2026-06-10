package com.kaoshi.exam.dto;

import jakarta.validation.Valid;

import java.util.List;

public record SubmitAttemptRequest(
        @Valid List<SubmitAnswerRequest> answers
) {
}
