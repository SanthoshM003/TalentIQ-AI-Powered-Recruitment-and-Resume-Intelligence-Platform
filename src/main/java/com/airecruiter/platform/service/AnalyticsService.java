package com.airecruiter.platform.service;

import com.airecruiter.platform.dto.AnalyticsDtos.AnalyticsResponse;
import com.airecruiter.platform.dto.AnalyticsDtos.SkillCount;
import com.airecruiter.platform.model.InterviewStatus;
import com.airecruiter.platform.repository.InterviewRepository;
import com.airecruiter.platform.repository.JobRepository;
import com.airecruiter.platform.repository.ResumeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final InterviewRepository interviewRepository;

    public AnalyticsResponse dashboard() {
        var resumes = resumeRepository.findAll();
        double averageScore = resumes.stream()
                .map(resume -> resume.getScore() == null ? 0.0 : resume.getScore())
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        Map<String, Long> skillCounts = resumes.stream()
                .flatMap(resume -> resume.getSkills().stream())
                .collect(Collectors.groupingBy(String::toString, Collectors.counting()));

        List<SkillCount> topSkills = skillCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(8)
                .map(entry -> new SkillCount(entry.getKey(), entry.getValue()))
                .toList();

        return new AnalyticsResponse(
                resumes.size(),
                jobRepository.count(),
                interviewRepository.countByStatus(InterviewStatus.SCHEDULED),
                Math.round(averageScore * 100.0) / 100.0,
                topSkills
        );
    }
}
