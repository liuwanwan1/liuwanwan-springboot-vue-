package com.kaoshi.exam.repository;

import com.kaoshi.exam.model.AttemptStatus;
import com.kaoshi.exam.model.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findAllByOrderByStartedAtDesc();

    List<ExamAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    List<ExamAttempt> findByExamIdOrderByStartedAtDesc(Long examId);

    List<ExamAttempt> findByStatus(AttemptStatus status);

    long countByStatus(AttemptStatus status);
}
