package com.airecruiter.platform.dto;

import com.airecruiter.platform.model.InterviewStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public class InterviewDtos {
    public record ScheduleInterviewRequest(
            @NotNull Long resumeId,
            @NotNull Long jobId,
            @NotNull @Future Instant scheduledAt,
            String meetingLink,
            String notes
    ) {
    }

    public record InterviewResponse(
            Long interviewId,
            Long resumeId,
            String candidateName,
            Long jobId,
            String jobTitle,
            Instant scheduledAt,
            String meetingLink,
            String notes,
            InterviewStatus status
    ) {
    }
}
