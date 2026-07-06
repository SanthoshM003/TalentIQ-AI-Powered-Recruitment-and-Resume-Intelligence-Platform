package com.airecruiter.platform.dto;

import java.util.List;

public class AnalyticsDtos {
    public record SkillCount(String skill, long count) {
    }

    public record AnalyticsResponse(
            long totalCandidates,
            long totalJobs,
            long scheduledInterviews,
            double averageScore,
            List<SkillCount> topSkills
    ) {
    }
}
