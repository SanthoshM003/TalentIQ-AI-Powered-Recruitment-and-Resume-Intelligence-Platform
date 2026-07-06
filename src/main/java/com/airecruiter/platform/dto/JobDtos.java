package com.airecruiter.platform.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

public class JobDtos {
    public record JobRequest(
            @NotBlank String title,
            @NotBlank String description,
            List<String> requiredSkills
    ) {
    }

    public record JobResponse(
            Long jobId,
            String title,
            String description,
            List<String> requiredSkills,
            Instant createdAt
    ) {
    }
}
