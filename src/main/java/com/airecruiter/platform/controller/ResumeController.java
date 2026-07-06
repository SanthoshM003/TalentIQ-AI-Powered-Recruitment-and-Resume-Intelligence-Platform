package com.airecruiter.platform.controller;

import com.airecruiter.platform.dto.ResumeDtos.InterviewQuestionsResponse;
import com.airecruiter.platform.dto.ResumeDtos.MatchRequest;
import com.airecruiter.platform.dto.ResumeDtos.ResumeSuggestionsResponse;
import com.airecruiter.platform.dto.ResumeDtos.ResumeResponse;
import com.airecruiter.platform.service.ResumeService;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    public ResumeResponse upload(@RequestParam("file") MultipartFile file, Authentication authentication) throws IOException {
        return resumeService.upload(file, authentication);
    }

    @GetMapping("/ranked")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public List<ResumeResponse> ranked() {
        return resumeService.ranked();
    }

    @PostMapping("/match")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResumeResponse match(@RequestBody MatchRequest request) {
        return resumeService.match(request.resumeId(), request.jobId());
    }

    @GetMapping("/{resumeId}/questions")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public InterviewQuestionsResponse questions(@PathVariable Long resumeId) {
        return new InterviewQuestionsResponse(resumeService.interviewQuestions(resumeId));
    }

    @GetMapping("/{resumeId}/suggestions")
    public ResumeSuggestionsResponse suggestions(
            @PathVariable Long resumeId,
            @RequestParam(required = false) Long jobId
    ) {
        return new ResumeSuggestionsResponse(resumeService.improvementSuggestions(resumeId, jobId));
    }
}
