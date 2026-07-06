package com.airecruiter.platform.dto;

import java.time.Instant;
import java.util.List;

public class ResumeDtos {
    public record ResumeResponse(
            Long resumeId,
            Long userId,
            String candidateName,
            String originalFileName,
            List<String> skills,
            Double experience,
            Double score,
            Instant uploadedAt
    ) {
    }

    public record MatchRequest(Long resumeId, Long jobId) {
    }

    public record InterviewQuestionsRequest(List<String> skills) {
    }

    public record InterviewQuestionsResponse(List<String> questions) {
    }

    public record ResumeSuggestionsResponse(List<String> suggestions) {
    }
}
