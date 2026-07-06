package com.airecruiter.platform.dto;

import java.util.List;

public class AiDtos {
    public record ParseResumeRequest(String fileName, String content) {
    }

    public record ParseResumeResponse(String name, List<String> skills, Double experience, String rawText) {
    }

    public record MatchRequest(List<String> candidateSkills, String jobDescription, List<String> requiredSkills) {
    }

    public record MatchResponse(Double score) {
    }

    public record QuestionsRequest(List<String> skills) {
    }

    public record QuestionsResponse(List<String> questions) {
    }

    public record SuggestionsRequest(List<String> skills, String rawText, String jobDescription, List<String> requiredSkills) {
    }

    public record SuggestionsResponse(List<String> suggestions) {
    }
}
