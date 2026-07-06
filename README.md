# AI-Powered Smart Recruitment & Resume Screening Platform

Full-stack HR Tech platform for resume upload, parsing, AI skill extraction, job matching, candidate ranking, interview question generation, email notification hooks, interview scheduling, analytics, and resume improvement suggestions.

## Project Structure

```text
backend/      Java 17 Spring Boot REST API with JWT, JPA, PostgreSQL
ai-service/   FastAPI service for NLP-style resume intelligence
frontend/     React + TypeScript + Tailwind recruiter dashboard
agent/        Notes about AI agent responsibilities
```

## Features

- JWT authentication with `ADMIN`, `HR`, and `CANDIDATE` roles.
- Resume upload API: `POST /api/resume/upload`.
- PDF/text resume parsing with skill extraction.
- AI candidate-job match scoring.
- Candidate ranking dashboard.
- Interview question generator.
- Resume improvement suggestions.
- Interview scheduling with email notification log hooks.
- Analytics dashboard for candidates, jobs, interviews, average score, and top skills.

## Step-by-Step Execution

### 1. Start PostgreSQL

Install Docker Desktop, then run this from the project root:

```bash
docker compose up -d
```

Expected output:

```text
Container ai-recruiter-postgres Started
```

### 2. Start the AI Service

Install Python 3.11+ first. If `python` is not recognized, reinstall Python and enable `Add python.exe to PATH`.

Open a terminal:

```bash
cd ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Expected output:

```text
Uvicorn running on http://127.0.0.1:8000
```

Check it:

```bash
curl http://localhost:8000/health
```

Expected output:

```json
{"status":"ok"}
```

### 3. Start the Spring Boot Backend

Install JDK 17+ and Maven. If Maven says `JAVA_HOME` is not defined, set it in PowerShell before running Maven:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.10"
```

Open a second terminal:

```bash
cd backend
mvn spring-boot:run
```

Expected output:

```text
Tomcat started on port 8080
Started AiRecruiterPlatformApplication
```

### 4. Start the React Frontend

Open a third terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Expected output:

```text
Local: http://localhost:5173/
```

Open [http://localhost:5173](http://localhost:5173).

## Demo Flow

1. Register as `HR`.
2. Create a job:

```text
Title: Java Developer
Description: Looking for Java developer with Spring Boot and SQL
Skills: Java, Spring Boot, SQL
```

3. Upload `sample-resume.txt`.
4. Click `Match` in the candidate table.
5. Click `Generate` under Interview Questions.
6. Click `Analyze` under Resume Suggestions.
7. Schedule an interview. The backend logs the email notification event.

## Useful API Calls

Register:

```bash
curl -X POST http://localhost:8080/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Santhosh HR\",\"email\":\"hr@example.com\",\"password\":\"password123\",\"role\":\"HR\"}"
```

Create a job, upload resumes, and schedule interviews from the frontend after login.

## Notes

The email feature is implemented as a notification service that logs queued emails. To send real email, connect `EmailNotificationService` to SMTP or a provider such as SendGrid, Amazon SES, or Mailgun.
