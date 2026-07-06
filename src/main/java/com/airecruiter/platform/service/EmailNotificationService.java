package com.airecruiter.platform.service;

import com.airecruiter.platform.model.Interview;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailNotificationService {

    public void sendInterviewScheduled(Interview interview) {
        log.info(
                "Email notification queued: candidate={} email={} job={} scheduledAt={} meetingLink={}",
                interview.getResume().getUser().getName(),
                interview.getResume().getUser().getEmail(),
                interview.getJob().getTitle(),
                interview.getScheduledAt(),
                interview.getMeetingLink()
        );
    }

    public void sendResumeUploaded(String email, String candidateName) {
        log.info("Email notification queued: resume uploaded for candidate={} email={}", candidateName, email);
    }
}
