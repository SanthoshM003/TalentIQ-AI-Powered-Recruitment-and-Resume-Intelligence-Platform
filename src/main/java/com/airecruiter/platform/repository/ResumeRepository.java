package com.airecruiter.platform.repository;

import com.airecruiter.platform.model.Resume;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findAllByOrderByScoreDescUploadedAtDesc();
}
