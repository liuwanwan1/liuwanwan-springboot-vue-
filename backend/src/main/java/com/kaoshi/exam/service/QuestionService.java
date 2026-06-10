package com.kaoshi.exam.service;

import com.kaoshi.exam.dto.Mapper;
import com.kaoshi.exam.dto.QuestionDto;
import com.kaoshi.exam.dto.QuestionRequest;
import com.kaoshi.exam.exception.BadRequestException;
import com.kaoshi.exam.exception.NotFoundException;
import com.kaoshi.exam.model.Question;
import com.kaoshi.exam.model.QuestionType;
import com.kaoshi.exam.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AccessService accessService;

    public QuestionService(QuestionRepository questionRepository, AccessService accessService) {
        this.questionRepository = questionRepository;
        this.accessService = accessService;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> list() {
        accessService.requireAdmin();
        return questionRepository.findAll().stream()
                .map(question -> Mapper.toQuestionDto(question, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionDto get(Long id) {
        accessService.requireAdmin();
        return Mapper.toQuestionDto(findQuestion(id), true);
    }

    @Transactional
    public QuestionDto create(QuestionRequest request) {
        accessService.requireAdmin();
        Question question = new Question();
        apply(question, request);
        Question saved = questionRepository.save(question);
        return Mapper.toQuestionDto(saved, true);
    }

    @Transactional
    public QuestionDto update(Long id, QuestionRequest request) {
        accessService.requireAdmin();
        Question question = findQuestion(id);
        apply(question, request);
        question.setUpdatedAt(Instant.now());
        return Mapper.toQuestionDto(question, true);
    }

    @Transactional
    public void delete(Long id) {
        accessService.requireAdmin();
        Question question = findQuestion(id);
        questionRepository.delete(question);
    }

    public Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question not found: " + id));
    }

    private void apply(Question question, QuestionRequest request) {
        List<String> options = cleanList(request.options());
        List<String> correctAnswers = cleanList(request.correctAnswers());
        if (request.type() == QuestionType.TRUE_FALSE && options.isEmpty()) {
            options = List.of("true", "false");
        }
        validateQuestion(request.type(), options, correctAnswers);

        question.setTitle(request.title().trim());
        question.setType(request.type());
        question.setOptions(options);
        question.setCorrectAnswers(correctAnswers);
        question.setExplanation(trimToNull(request.explanation()));
        question.setCategory(trimToNull(request.category()));
    }

    private void validateQuestion(QuestionType type, List<String> options, List<String> correctAnswers) {
        if (type == QuestionType.TRUE_FALSE) {
            if (correctAnswers.size() != 1 || correctAnswers.stream().noneMatch(answer -> answer.equalsIgnoreCase("true") || answer.equalsIgnoreCase("false"))) {
                throw new BadRequestException("True/false question must have one correct answer: true or false");
            }
        } else {
            if (options.size() < 2) {
                throw new BadRequestException("Choice question must have at least two options");
            }
            if (correctAnswers.isEmpty()) {
                throw new BadRequestException("Question must have at least one correct answer");
            }
            if (!options.containsAll(correctAnswers)) {
                throw new BadRequestException("Correct answers must be included in options");
            }
        }

        if (type == QuestionType.SINGLE && correctAnswers.size() != 1) {
            throw new BadRequestException("Single choice question must have exactly one correct answer");
        }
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

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
