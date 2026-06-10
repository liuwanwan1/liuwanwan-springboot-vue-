package com.kaoshi.exam.service;

import com.kaoshi.exam.dto.AttemptDto;
import com.kaoshi.exam.dto.Mapper;
import com.kaoshi.exam.dto.SubmitAnswerRequest;
import com.kaoshi.exam.dto.SubmitAttemptRequest;
import com.kaoshi.exam.exception.BadRequestException;
import com.kaoshi.exam.exception.ForbiddenException;
import com.kaoshi.exam.exception.NotFoundException;
import com.kaoshi.exam.model.AttemptAnswer;
import com.kaoshi.exam.model.AttemptStatus;
import com.kaoshi.exam.model.Exam;
import com.kaoshi.exam.model.ExamAttempt;
import com.kaoshi.exam.model.ExamQuestion;
import com.kaoshi.exam.model.User;
import com.kaoshi.exam.repository.ExamAttemptRepository;
import com.kaoshi.exam.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AttemptService {

    private final ExamAttemptRepository attemptRepository;
    private final ExamService examService;
    private final AccessService accessService;

    public AttemptService(ExamAttemptRepository attemptRepository, ExamService examService, AccessService accessService) {
        this.attemptRepository = attemptRepository;
        this.examService = examService;
        this.accessService = accessService;
    }

    @Transactional
    public AttemptDto startExam(Long examId) {
        accessService.requireStudent();
        User student = accessService.currentUserEntity();
        Exam exam = examService.findExam(examId);
        examService.ensurePublished(exam);

        ExamAttempt attempt = new ExamAttempt();
        attempt.setExam(exam);
        attempt.setStudent(student);
        attempt.setMaxScore(totalScore(exam));
        ExamAttempt saved = attemptRepository.save(attempt);
        return Mapper.toAttemptDto(saved, true, false, false);
    }

    @Transactional
    public AttemptDto submit(Long attemptId, SubmitAttemptRequest request) {
        accessService.requireStudent();
        CurrentUser currentUser = accessService.currentUser();
        ExamAttempt attempt = findAttempt(attemptId);
        ensureOwner(attempt, currentUser);

        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            throw new BadRequestException("Attempt has already been submitted");
        }

        Map<Long, SubmitAnswerRequest> submitted = (request.answers() == null ? List.<SubmitAnswerRequest>of() : request.answers()).stream()
                .collect(Collectors.toMap(SubmitAnswerRequest::questionId, Function.identity(), (left, right) -> right));

        BigDecimal total = BigDecimal.ZERO;
        List<AttemptAnswer> answers = new ArrayList<>();
        for (ExamQuestion examQuestion : attempt.getExam().getQuestions()) {
            SubmitAnswerRequest submittedAnswer = submitted.get(examQuestion.getQuestion().getId());
            List<String> selectedAnswers = cleanList(submittedAnswer == null ? null : submittedAnswer.selectedAnswers());
            boolean correct = normalize(selectedAnswers).equals(normalize(examQuestion.getQuestion().getCorrectAnswers()));
            BigDecimal awarded = correct ? examQuestion.getScore() : BigDecimal.ZERO;
            total = total.add(awarded);

            AttemptAnswer answer = new AttemptAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(examQuestion.getQuestion());
            answer.setSelectedAnswers(selectedAnswers);
            answer.setCorrect(correct);
            answer.setScoreAwarded(awarded);
            answer.setMaxScore(examQuestion.getScore());
            answers.add(answer);
        }

        attempt.getAnswers().clear();
        attempt.getAnswers().addAll(answers);
        attempt.setTotalScore(total);
        attempt.setMaxScore(totalScore(attempt.getExam()));
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(Instant.now());

        return Mapper.toAttemptDto(attempt, true, true, true);
    }

    @Transactional(readOnly = true)
    public List<AttemptDto> listForCurrentUser() {
        CurrentUser currentUser = accessService.currentUser();
        List<ExamAttempt> attempts = accessService.isAdmin()
                ? attemptRepository.findAllByOrderByStartedAtDesc()
                : attemptRepository.findByStudentIdOrderByStartedAtDesc(currentUser.id());
        return attempts.stream()
                .map(attempt -> Mapper.toAttemptDto(attempt, false, false, attempt.getStatus() == AttemptStatus.SUBMITTED))
                .toList();
    }

    @Transactional(readOnly = true)
    public AttemptDto getForCurrentUser(Long id) {
        CurrentUser currentUser = accessService.currentUser();
        ExamAttempt attempt = findAttempt(id);
        if (!accessService.isAdmin()) {
            ensureOwner(attempt, currentUser);
        }
        boolean submitted = attempt.getStatus() == AttemptStatus.SUBMITTED;
        return Mapper.toAttemptDto(attempt, true, true, submitted || accessService.isAdmin());
    }

    public ExamAttempt findAttempt(Long id) {
        return attemptRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Attempt not found: " + id));
    }

    private void ensureOwner(ExamAttempt attempt, CurrentUser currentUser) {
        if (!attempt.getStudent().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Cannot access another student's attempt");
        }
    }

    private BigDecimal totalScore(Exam exam) {
        return exam.getQuestions().stream()
                .map(ExamQuestion::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<String> cleanList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(value -> value != null && !value.trim().isEmpty())
                .map(String::trim)
                .toList();
    }

    private Set<String> normalize(List<String> values) {
        return values.stream()
                .map(value -> value.trim().toLowerCase())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
