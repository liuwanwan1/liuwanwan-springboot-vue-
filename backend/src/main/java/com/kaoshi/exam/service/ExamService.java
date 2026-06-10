package com.kaoshi.exam.service;

import com.kaoshi.exam.dto.ExamDto;
import com.kaoshi.exam.dto.ExamQuestionRequest;
import com.kaoshi.exam.dto.ExamRequest;
import com.kaoshi.exam.dto.Mapper;
import com.kaoshi.exam.exception.BadRequestException;
import com.kaoshi.exam.exception.ForbiddenException;
import com.kaoshi.exam.exception.NotFoundException;
import com.kaoshi.exam.model.Exam;
import com.kaoshi.exam.model.ExamQuestion;
import com.kaoshi.exam.model.ExamStatus;
import com.kaoshi.exam.model.Question;
import com.kaoshi.exam.repository.ExamRepository;
import com.kaoshi.exam.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final AccessService accessService;

    public ExamService(ExamRepository examRepository, QuestionRepository questionRepository, AccessService accessService) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.accessService = accessService;
    }

    @Transactional(readOnly = true)
    public List<ExamDto> listForAdmin() {
        accessService.requireAdmin();
        return examRepository.findAll().stream()
                .map(exam -> Mapper.toExamDto(exam, true, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExamDto> listPublishedForStudent() {
        accessService.requireStudent();
        return examRepository.findByStatusOrderByCreatedAtDesc(ExamStatus.PUBLISHED).stream()
                .map(exam -> Mapper.toExamDto(exam, false, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public ExamDto getForAdmin(Long id) {
        accessService.requireAdmin();
        return Mapper.toExamDto(findExam(id), true, true);
    }

    @Transactional(readOnly = true)
    public ExamDto getPublishedForStudent(Long id) {
        accessService.requireStudent();
        Exam exam = findExam(id);
        ensurePublished(exam);
        return Mapper.toExamDto(exam, true, false);
    }

    @Transactional
    public ExamDto create(ExamRequest request) {
        accessService.requireAdmin();
        Exam exam = new Exam();
        apply(exam, request);
        Exam saved = examRepository.save(exam);
        return Mapper.toExamDto(saved, true, true);
    }

    @Transactional
    public ExamDto update(Long id, ExamRequest request) {
        accessService.requireAdmin();
        Exam exam = findExam(id);
        apply(exam, request);
        exam.setUpdatedAt(Instant.now());
        return Mapper.toExamDto(exam, true, true);
    }

    @Transactional
    public ExamDto publish(Long id) {
        accessService.requireAdmin();
        Exam exam = findExam(id);
        if (exam.getQuestions().isEmpty()) {
            throw new BadRequestException("Cannot publish an exam without questions");
        }
        exam.setStatus(ExamStatus.PUBLISHED);
        exam.setUpdatedAt(Instant.now());
        return Mapper.toExamDto(exam, true, true);
    }

    @Transactional
    public void delete(Long id) {
        accessService.requireAdmin();
        examRepository.delete(findExam(id));
    }

    public Exam findExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exam not found: " + id));
    }

    public void ensurePublished(Exam exam) {
        if (exam.getStatus() != ExamStatus.PUBLISHED) {
            throw new ForbiddenException("Exam is not published");
        }
    }

    private void apply(Exam exam, ExamRequest request) {
        exam.setTitle(request.title().trim());
        exam.setDescription(trimToNull(request.description()));
        exam.setDurationMinutes(request.durationMinutes());
        syncQuestions(exam, request.questions() == null ? List.of() : request.questions());
    }

    private void syncQuestions(Exam exam, List<ExamQuestionRequest> requestedQuestions) {
        Set<Long> seen = new HashSet<>();
        exam.getQuestions().clear();

        int index = 1;
        for (ExamQuestionRequest requested : requestedQuestions) {
            if (!seen.add(requested.questionId())) {
                throw new BadRequestException("Duplicate question in exam: " + requested.questionId());
            }
            Question question = questionRepository.findById(requested.questionId())
                    .orElseThrow(() -> new NotFoundException("Question not found: " + requested.questionId()));
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExam(exam);
            examQuestion.setQuestion(question);
            examQuestion.setScore(requested.score());
            examQuestion.setSortOrder(requested.sortOrder() == null ? index : requested.sortOrder());
            exam.getQuestions().add(examQuestion);
            index++;
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
