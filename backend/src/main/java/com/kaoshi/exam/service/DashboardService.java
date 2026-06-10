package com.kaoshi.exam.service;

import com.kaoshi.exam.dto.DashboardStatsDto;
import com.kaoshi.exam.model.AttemptStatus;
import com.kaoshi.exam.model.ExamStatus;
import com.kaoshi.exam.model.UserRole;
import com.kaoshi.exam.repository.ExamAttemptRepository;
import com.kaoshi.exam.repository.ExamRepository;
import com.kaoshi.exam.repository.QuestionRepository;
import com.kaoshi.exam.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final ExamAttemptRepository attemptRepository;
    private final AccessService accessService;

    public DashboardService(
            UserRepository userRepository,
            QuestionRepository questionRepository,
            ExamRepository examRepository,
            ExamAttemptRepository attemptRepository,
            AccessService accessService
    ) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
        this.attemptRepository = attemptRepository;
        this.accessService = accessService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto stats() {
        accessService.requireAdmin();
        var submittedAttempts = attemptRepository.findByStatus(AttemptStatus.SUBMITTED);
        BigDecimal averageScore = submittedAttempts.isEmpty()
                ? BigDecimal.ZERO
                : submittedAttempts.stream()
                .map(attempt -> attempt.getTotalScore())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(submittedAttempts.size()), 2, RoundingMode.HALF_UP);

        return new DashboardStatsDto(
                userRepository.count(),
                userRepository.countByRole(UserRole.STUDENT),
                questionRepository.count(),
                examRepository.count(),
                examRepository.findByStatusOrderByCreatedAtDesc(ExamStatus.PUBLISHED).size(),
                attemptRepository.count(),
                attemptRepository.countByStatus(AttemptStatus.SUBMITTED),
                averageScore
        );
    }
}
