package com.kaoshi.exam.repository;

import com.kaoshi.exam.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {
}
