package com.airecruiter.platform.service;

import com.airecruiter.platform.dto.InterviewDtos.InterviewResponse;
import com.airecruiter.platform.dto.InterviewDtos.ScheduleInterviewRequest;
import com.airecruiter.platform.model.Interview;
import com.airecruiter.platform.model.Job;
import com.airecruiter.platform.model.Resume;
import com.airecruiter.platform.repository.InterviewRepository;
import com.airecruiter.platform.repository.ResumeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final ResumeRepository resumeRepository;
    private final JobService jobService;
    private final EmailNotificationService emailNotificationService;

    public InterviewResponse schedule(ScheduleInterviewRequest request) {
        Resume resume = resumeRepository.findById(request.resumeId())
                .orElseThrow(() -> new IllegalArgumentException("Resume not found"));
        Job job = jobService.get(request.jobId());

        Interview interview = new Interview();
        interview.setResume(resume);
        interview.setJob(job);
        interview.setScheduledAt(request.scheduledAt());
        interview.setMeetingLink(request.meetingLink());
        interview.setNotes(request.notes());

        Interview saved = interviewRepository.save(interview);
        emailNotificationService.sendInterviewScheduled(saved);
        return toResponse(saved);
    }

    public List<InterviewResponse> list() {
        return interviewRepository.findAllByOrderByScheduledAtAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    private InterviewResponse toResponse(Interview interview) {
        return new InterviewResponse(
                interview.getInterviewId(),
                interview.getResume().getResumeId(),
                interview.getResume().getUser().getName(),
                interview.getJob().getJobId(),
                interview.getJob().getTitle(),
                interview.getScheduledAt(),
                interview.getMeetingLink(),
                interview.getNotes(),
                interview.getStatus()
        );
    }
}
