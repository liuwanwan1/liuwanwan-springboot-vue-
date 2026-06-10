package com.kaoshi.exam.controller;

import com.kaoshi.exam.dto.AttemptDto;
import com.kaoshi.exam.dto.SubmitAttemptRequest;
import com.kaoshi.exam.service.AttemptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/attempts", "/api/student/attempts"})
public class AttemptController {

    private final AttemptService attemptService;

    public AttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @GetMapping
    public List<AttemptDto> list() {
        return attemptService.listForCurrentUser();
    }

    @GetMapping("/{id}")
    public AttemptDto get(@PathVariable Long id) {
        return attemptService.getForCurrentUser(id);
    }

    @PostMapping("/{id}/submit")
    public AttemptDto submit(@PathVariable Long id, @Valid @RequestBody SubmitAttemptRequest request) {
        return attemptService.submit(id, request);
    }
}
