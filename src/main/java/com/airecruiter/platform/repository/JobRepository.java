package com.airecruiter.platform.repository;

import com.airecruiter.platform.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}
