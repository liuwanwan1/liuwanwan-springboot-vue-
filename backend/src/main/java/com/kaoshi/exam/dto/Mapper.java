package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.AttemptAnswer;
import com.kaoshi.exam.model.Exam;
import com.kaoshi.exam.model.ExamAttempt;
import com.kaoshi.exam.model.ExamQuestion;
import com.kaoshi.exam.model.Question;
import com.kaoshi.exam.model.User;
import com.kaoshi.exam.security.CurrentUser;

import java.math.BigDecimal;
import java.util.List;

public final class Mapper {

    private Mapper() {
    }

    public static UserDto toUserDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getDisplayName(), user.getRole());
    }

    public static UserDto toUserDto(CurrentUser user) {
        return new UserDto(user.id(), user.username(), user.displayName(), user.role());
    }

    public static QuestionDto toQuestionDto(Question question, boolean includeCorrectAnswers) {
        return new QuestionDto(
                question.getId(),
                question.getTitle(),
                question.getType(),
                List.copyOf(question.getOptions()),
                includeCorrectAnswers ? List.copyOf(question.getCorrectAnswers()) : null,
                question.getExplanation(),
                question.getCategory(),
                question.getCreatedAt(),
                question.getUpdatedAt()
        );
    }

    public static ExamQuestionDto toExamQuestionDto(ExamQuestion examQuestion, boolean includeCorrectAnswers) {
        Question question = examQuestion.getQuestion();
        return new ExamQuestionDto(
                examQuestion.getId(),
                question.getId(),
                examQuestion.getScore(),
                examQuestion.getSortOrder(),
                toQuestionDto(question, includeCorrectAnswers)
        );
    }

    public static ExamDto toExamDto(Exam exam, boolean includeQuestions, boolean includeCorrectAnswers) {
        List<ExamQuestionDto> questions = includeQuestions
                ? exam.getQuestions().stream()
                .map(question -> toExamQuestionDto(question, includeCorrectAnswers))
                .toList()
                : null;
        BigDecimal totalScore = exam.getQuestions().stream()
                .map(ExamQuestion::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ExamDto(
                exam.getId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getDurationMinutes(),
                exam.getStatus(),
                exam.getQuestions().size(),
                totalScore,
                questions,
                exam.getCreatedAt(),
                exam.getUpdatedAt()
        );
    }

    public static AttemptAnswerDto toAttemptAnswerDto(AttemptAnswer answer, boolean includeCorrectAnswers) {
        return new AttemptAnswerDto(
                answer.getId(),
                answer.getQuestion().getId(),
                answer.getQuestion().getTitle(),
                List.copyOf(answer.getSelectedAnswers()),
                includeCorrectAnswers ? List.copyOf(answer.getQuestion().getCorrectAnswers()) : null,
                answer.getCorrect(),
                answer.getScoreAwarded(),
                answer.getMaxScore()
        );
    }

    public static AttemptDto toAttemptDto(
            ExamAttempt attempt,
            boolean includeExamQuestions,
            boolean includeAnswers,
            boolean includeCorrectAnswers
    ) {
        List<AttemptAnswerDto> answers = includeAnswers
                ? attempt.getAnswers().stream()
                .map(answer -> toAttemptAnswerDto(answer, includeCorrectAnswers))
                .toList()
                : null;
        return new AttemptDto(
                attempt.getId(),
                attempt.getExam().getId(),
                attempt.getExam().getTitle(),
                toUserDto(attempt.getStudent()),
                attempt.getStatus(),
                attempt.getTotalScore(),
                attempt.getMaxScore(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                includeExamQuestions ? toExamDto(attempt.getExam(), true, includeCorrectAnswers) : null,
                answers
        );
    }
}
