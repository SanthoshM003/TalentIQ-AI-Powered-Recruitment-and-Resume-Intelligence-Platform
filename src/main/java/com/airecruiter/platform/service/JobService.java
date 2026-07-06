package com.airecruiter.platform.service;

import com.airecruiter.platform.dto.JobDtos.JobRequest;
import com.airecruiter.platform.dto.JobDtos.JobResponse;
import com.airecruiter.platform.model.Job;
import com.airecruiter.platform.repository.JobRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    public JobResponse create(JobRequest request) {
        Job job = new Job();
        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setRequiredSkills(request.requiredSkills() == null ? List.of() : request.requiredSkills());
        return toResponse(jobRepository.save(job));
    }

    public List<JobResponse> list() {
        return jobRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Job get(Long id) {
        return jobRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getJobId(),
                job.getTitle(),
                job.getDescription(),
                job.getRequiredSkills(),
                job.getCreatedAt()
        );
    }
}
