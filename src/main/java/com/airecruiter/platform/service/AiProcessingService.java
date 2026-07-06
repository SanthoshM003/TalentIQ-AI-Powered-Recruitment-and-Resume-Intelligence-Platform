package com.airecruiter.platform.service;

import com.airecruiter.platform.dto.AiDtos.MatchRequest;
import com.airecruiter.platform.dto.AiDtos.MatchResponse;
import com.airecruiter.platform.dto.AiDtos.ParseResumeRequest;
import com.airecruiter.platform.dto.AiDtos.ParseResumeResponse;
import com.airecruiter.platform.dto.AiDtos.QuestionsRequest;
import com.airecruiter.platform.dto.AiDtos.QuestionsResponse;
import com.airecruiter.platform.dto.AiDtos.SuggestionsRequest;
import com.airecruiter.platform.dto.AiDtos.SuggestionsResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AiProcessingService {

    private final RestClient restClient;

    public AiProcessingService(@Value("${app.ai-service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public ParseResumeResponse parseResume(String fileName, String content) {
        try {
            return restClient.post()
                    .uri("/parse-resume")
                    .body(new ParseResumeRequest(fileName, content))
                    .retrieve()
                    .body(ParseResumeResponse.class);
        } catch (RuntimeException ex) {
            return new ParseResumeResponse(null, List.of(), 0.0, content);
        }
    }

    public double matchScore(List<String> candidateSkills, String jobDescription, List<String> requiredSkills) {
        try {
            MatchResponse response = restClient.post()
                    .uri("/match")
                    .body(new MatchRequest(candidateSkills, jobDescription, requiredSkills))
                    .retrieve()
                    .body(MatchResponse.class);
            return response == null || response.score() == null ? 0.0 : response.score();
        } catch (RuntimeException ex) {
            return fallbackScore(candidateSkills, requiredSkills);
        }
    }

    public List<String> questionsForSkills(List<String> skills) {
        try {
            QuestionsResponse response = restClient.post()
                    .uri("/generate-questions")
                    .body(new QuestionsRequest(skills))
                    .retrieve()
                    .body(QuestionsResponse.class);
            return response == null ? List.of() : response.questions();
        } catch (RuntimeException ex) {
            return skills.stream()
                    .limit(5)
                    .map(skill -> "Explain your practical experience with " + skill + ".")
                    .toList();
        }
    }

    public List<String> improvementSuggestions(
            List<String> skills,
            String rawText,
            String jobDescription,
            List<String> requiredSkills
    ) {
        try {
            SuggestionsResponse response = restClient.post()
                    .uri("/resume-suggestions")
                    .body(new SuggestionsRequest(skills, rawText, jobDescription, requiredSkills))
                    .retrieve()
                    .body(SuggestionsResponse.class);
            return response == null ? List.of() : response.suggestions();
        } catch (RuntimeException ex) {
            return List.of(
                    "Add measurable project outcomes, such as performance gains, revenue impact, or user scale.",
                    "Move the most relevant skills closer to the top of the resume.",
                    "Tailor the summary section to match the target job description."
            );
        }
    }

    private double fallbackScore(List<String> candidateSkills, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 0.0;
        }
        long matches = requiredSkills.stream()
                .filter(required -> candidateSkills.stream()
                        .anyMatch(skill -> skill.equalsIgnoreCase(required)))
                .count();
        return Math.round((matches * 10000.0) / requiredSkills.size()) / 100.0;
    }
}
