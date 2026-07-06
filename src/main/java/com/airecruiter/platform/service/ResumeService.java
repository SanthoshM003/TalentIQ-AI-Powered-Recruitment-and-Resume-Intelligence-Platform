package com.airecruiter.platform.service;

import com.airecruiter.platform.dto.AiDtos.ParseResumeResponse;
import com.airecruiter.platform.dto.ResumeDtos.ResumeResponse;
import com.airecruiter.platform.model.Job;
import com.airecruiter.platform.model.Resume;
import com.airecruiter.platform.model.User;
import com.airecruiter.platform.repository.ResumeRepository;
import com.airecruiter.platform.repository.UserRepository;
import com.airecruiter.platform.security.UserPrincipal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final AiProcessingService aiProcessingService;
    private final JobService jobService;
    private final EmailNotificationService emailNotificationService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public ResumeResponse upload(MultipartFile file, Authentication authentication) throws IOException {
        User user = currentUser(authentication);
        Files.createDirectories(Path.of(uploadDir));
        String originalFileName = file.getOriginalFilename() == null ? "resume.txt" : file.getOriginalFilename();
        String storedFileName = UUID.randomUUID() + "-" + originalFileName;
        Path destination = Path.of(uploadDir, storedFileName);
        file.transferTo(destination);

        String content = extractText(file, destination);
        ParseResumeResponse parsed = aiProcessingService.parseResume(originalFileName, content);

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setOriginalFileName(originalFileName);
        resume.setStoredFileName(storedFileName);
        resume.setRawText(parsed == null ? content : parsed.rawText());
        resume.setSkills(parsed == null || parsed.skills() == null ? List.of() : parsed.skills());
        resume.setExperience(parsed == null ? 0.0 : parsed.experience());
        resume.setScore(0.0);
        Resume saved = resumeRepository.save(resume);
        emailNotificationService.sendResumeUploaded(user.getEmail(), user.getName());
        return toResponse(saved);
    }

    public ResumeResponse match(Long resumeId, Long jobId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found"));
        Job job = jobService.get(jobId);
        double score = aiProcessingService.matchScore(
                resume.getSkills(),
                job.getDescription(),
                job.getRequiredSkills()
        );
        resume.setScore(score);
        return toResponse(resumeRepository.save(resume));
    }

    public List<ResumeResponse> ranked() {
        return resumeRepository.findAllByOrderByScoreDescUploadedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<String> interviewQuestions(Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found"));
        return aiProcessingService.questionsForSkills(resume.getSkills());
    }

    public List<String> improvementSuggestions(Long resumeId, Long jobId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found"));
        Job job = jobId == null ? null : jobService.get(jobId);
        return aiProcessingService.improvementSuggestions(
                resume.getSkills(),
                resume.getRawText(),
                job == null ? "" : job.getDescription(),
                job == null ? List.of() : job.getRequiredSkills()
        );
    }

    private User currentUser(Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return userRepository.findById(principal.user().getId()).orElseThrow();
    }

    private String extractText(MultipartFile file, Path destination) throws IOException {
        String contentType = file.getContentType();
        String originalFileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if ("application/pdf".equalsIgnoreCase(contentType) || originalFileName.toLowerCase().endsWith(".pdf")) {
            try (PDDocument document = Loader.loadPDF(destination.toFile())) {
                return new PDFTextStripper().getText(document);
            }
        }
        return Files.readString(destination);
    }

    private ResumeResponse toResponse(Resume resume) {
        return new ResumeResponse(
                resume.getResumeId(),
                resume.getUser().getId(),
                resume.getUser().getName(),
                resume.getOriginalFileName(),
                resume.getSkills(),
                resume.getExperience(),
                resume.getScore(),
                resume.getUploadedAt()
        );
    }
}
