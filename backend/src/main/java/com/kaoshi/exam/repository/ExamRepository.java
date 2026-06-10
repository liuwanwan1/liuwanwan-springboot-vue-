package com.kaoshi.exam.repository;

import com.kaoshi.exam.model.Exam;
import com.kaoshi.exam.model.ExamStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByStatusOrderByCreatedAtDesc(ExamStatus status);
}
