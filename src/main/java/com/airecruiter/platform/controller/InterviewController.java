package com.airecruiter.platform.controller;

import com.airecruiter.platform.dto.InterviewDtos.InterviewResponse;
import com.airecruiter.platform.dto.InterviewDtos.ScheduleInterviewRequest;
import com.airecruiter.platform.service.InterviewService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'HR')")
public class InterviewController {

    private final InterviewService interviewService;

    @GetMapping
    public List<InterviewResponse> list() {
        return interviewService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse schedule(@Valid @RequestBody ScheduleInterviewRequest request) {
        return interviewService.schedule(request);
    }
}
