package com.kaoshi.exam.config;

import com.kaoshi.exam.model.Exam;
import com.kaoshi.exam.model.ExamQuestion;
import com.kaoshi.exam.model.ExamStatus;
import com.kaoshi.exam.model.Question;
import com.kaoshi.exam.model.QuestionType;
import com.kaoshi.exam.model.User;
import com.kaoshi.exam.model.UserRole;
import com.kaoshi.exam.repository.ExamRepository;
import com.kaoshi.exam.repository.QuestionRepository;
import com.kaoshi.exam.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;

    public DataSeeder(UserRepository userRepository, QuestionRepository questionRepository, ExamRepository examRepository) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        if (questionRepository.count() == 0) {
            List<Question> questions = questionRepository.saveAll(List.of(
                    question(
                            "Spring Boot 3 默认使用哪个 Jakarta EE 命名空间？",
                            QuestionType.SINGLE,
                            List.of("javax", "jakarta", "spring", "boot"),
                            List.of("jakarta"),
                            "Spring Boot 3 迁移到了 Jakarta EE 9+ 的 jakarta 命名空间。",
                            "Java"
                    ),
                    question(
                            "以下哪些是 HTTP 请求方法？",
                            QuestionType.MULTIPLE,
                            List.of("GET", "POST", "PUSH", "DELETE"),
                            List.of("GET", "POST", "DELETE"),
                            "GET、POST、DELETE 都是常见 HTTP 方法。",
                            "Web"
                    ),
                    question(
                            "JPA 的 @Entity 注解用于标记持久化实体。",
                            QuestionType.TRUE_FALSE,
                            List.of("true", "false"),
                            List.of("true"),
                            "被 @Entity 标记的类会映射到数据库表。",
                            "JPA"
                    ),
                    question(
                            "H2 数据库适合用于本地开发和演示。",
                            QuestionType.TRUE_FALSE,
                            List.of("true", "false"),
                            List.of("true"),
                            "H2 轻量、嵌入式，常用于开发和测试。",
                            "Database"
                    )
            ));
            seedExam(questions);
        } else if (examRepository.count() == 0) {
            seedExam(questionRepository.findAll());
        }
    }

    private void seedUsers() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setDisplayName("系统管理员");
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("student")) {
            User student = new User();
            student.setUsername("student");
            student.setPassword("student123");
            student.setDisplayName("示例学生");
            student.setRole(UserRole.STUDENT);
            userRepository.save(student);
        }
    }

    private void seedExam(List<Question> questions) {
        Exam exam = new Exam();
        exam.setTitle("Java Web 入门测试");
        exam.setDescription("一套用于演示登录、考试、提交和自动评分流程的示例试卷。");
        exam.setDurationMinutes(45);
        exam.setStatus(ExamStatus.PUBLISHED);

        int sort = 1;
        for (Question question : questions) {
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExam(exam);
            examQuestion.setQuestion(question);
            examQuestion.setScore(BigDecimal.valueOf(10));
            examQuestion.setSortOrder(sort++);
            exam.getQuestions().add(examQuestion);
        }
        examRepository.save(exam);
    }

    private Question question(
            String title,
            QuestionType type,
            List<String> options,
            List<String> correctAnswers,
            String explanation,
            String category
    ) {
        Question question = new Question();
        question.setTitle(title);
        question.setType(type);
        question.setOptions(options);
        question.setCorrectAnswers(correctAnswers);
        question.setExplanation(explanation);
        question.setCategory(category);
        return question;
    }
}
