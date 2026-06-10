package com.kaoshi.exam.controller;

import com.kaoshi.exam.dto.AttemptDto;
import com.kaoshi.exam.dto.ExamDto;
import com.kaoshi.exam.service.AttemptService;
import com.kaoshi.exam.service.ExamService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/exams")
public class StudentExamController {

    private final ExamService examService;
    private final AttemptService attemptService;

    public StudentExamController(ExamService examService, AttemptService attemptService) {
        this.examService = examService;
        this.attemptService = attemptService;
    }

    @GetMapping
    public List<ExamDto> listPublished() {
        return examService.listPublishedForStudent();
    }

    @GetMapping("/{id}")
    public ExamDto getPublished(@PathVariable Long id) {
        return examService.getPublishedForStudent(id);
    }

    @PostMapping("/{id}/start")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptDto start(@PathVariable Long id) {
        return attemptService.startExam(id);
    }
}
