package com.airecruiter.platform.repository;

import com.airecruiter.platform.model.Interview;
import com.airecruiter.platform.model.InterviewStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findAllByOrderByScheduledAtAsc();
    long countByStatus(InterviewStatus status);
}
