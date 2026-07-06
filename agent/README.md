# Agent Notes

This folder captures the implementation workflow for the AI-powered recruitment platform.

Core agent responsibilities:

- Resume parsing through the FastAPI AI service.
- Skill extraction from uploaded resume text.
- Candidate-job matching and score generation.
- Interview question generation.
- Resume improvement suggestions.

The running system is split into:

- `backend`: Java 17 Spring Boot API.
- `ai-service`: Python FastAPI NLP service.
- `frontend`: React TypeScript recruiter dashboard.
