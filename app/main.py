from collections import Counter
from typing import List
import re

from fastapi import FastAPI
from pydantic import BaseModel
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

app = FastAPI(title="AI Recruiter Processing Service")

KNOWN_SKILLS = [
    "Java", "Spring Boot", "Spring MVC", "Hibernate", "JPA", "SQL", "PostgreSQL",
    "MySQL", "React", "TypeScript", "JavaScript", "Tailwind CSS", "AWS", "Docker",
    "Kubernetes", "Python", "FastAPI", "NLP", "Transformers", "Sentence-BERT",
    "REST APIs", "JWT", "Spring Security", "Git", "Microservices"
]


class ParseResumeRequest(BaseModel):
    fileName: str | None = None
    content: str


class ParseResumeResponse(BaseModel):
    name: str | None
    skills: List[str]
    experience: float
    rawText: str


class MatchRequest(BaseModel):
    candidateSkills: List[str]
    jobDescription: str
    requiredSkills: List[str] = []


class MatchResponse(BaseModel):
    score: float


class QuestionsRequest(BaseModel):
    skills: List[str]


class QuestionsResponse(BaseModel):
    questions: List[str]


class SuggestionsRequest(BaseModel):
    skills: List[str]
    rawText: str = ""
    jobDescription: str = ""
    requiredSkills: List[str] = []


class SuggestionsResponse(BaseModel):
    suggestions: List[str]


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/parse-resume", response_model=ParseResumeResponse)
def parse_resume(request: ParseResumeRequest):
    text = request.content or ""
    return ParseResumeResponse(
        name=_guess_name(text),
        skills=_extract_skills(text),
        experience=_extract_experience(text),
        rawText=text,
    )


@app.post("/match", response_model=MatchResponse)
def match(request: MatchRequest):
    candidate_text = " ".join(request.candidateSkills)
    job_text = f"{request.jobDescription} {' '.join(request.requiredSkills)}"
    semantic_score = _similarity(candidate_text, job_text)
    required_score = _required_skill_score(request.candidateSkills, request.requiredSkills)
    score = round((semantic_score * 0.55) + (required_score * 0.45), 2)
    return MatchResponse(score=score)


@app.post("/generate-questions", response_model=QuestionsResponse)
def generate_questions(request: QuestionsRequest):
    questions = []
    templates = [
        "Explain a production problem you solved using {skill}.",
        "What tradeoffs do you consider when designing with {skill}?",
        "How would you test and debug an issue related to {skill}?"
    ]
    for skill in request.skills[:6]:
        questions.append(templates[len(questions) % len(templates)].format(skill=skill))
    if not questions:
        questions = ["Walk me through one project you are proud of and your technical contribution."]
    return QuestionsResponse(questions=questions)


@app.post("/resume-suggestions", response_model=SuggestionsResponse)
def resume_suggestions(request: SuggestionsRequest):
    missing = [
        skill for skill in request.requiredSkills
        if skill.lower() not in {candidate_skill.lower() for candidate_skill in request.skills}
    ]
    suggestions = []
    if missing:
        suggestions.append("Add evidence for these job-critical skills if you have them: " + ", ".join(missing[:5]) + ".")
    if not re.search(r"\d+%|\$\d+|\b\d+\s+(users|requests|projects|members|clients)\b", request.rawText, re.IGNORECASE):
        suggestions.append("Add measurable outcomes, such as percentages, scale, cost savings, or delivery speed.")
    if len(request.rawText.split()) < 250:
        suggestions.append("Expand project descriptions with context, action, technology used, and business result.")
    suggestions.append("Mirror important keywords from the job description in your summary and recent experience.")
    return SuggestionsResponse(suggestions=suggestions[:5])


def _guess_name(text: str) -> str | None:
    for line in text.splitlines():
        cleaned = line.strip()
        if cleaned and len(cleaned.split()) <= 4 and not any(char.isdigit() for char in cleaned):
            return cleaned
    return None


def _extract_skills(text: str) -> List[str]:
    found = []
    lowered = text.lower()
    for skill in KNOWN_SKILLS:
        if skill.lower() in lowered:
            found.append(skill)
    return found


def _extract_experience(text: str) -> float:
    matches = re.findall(r"(\d+(?:\.\d+)?)\+?\s*(?:years|yrs)", text, re.IGNORECASE)
    if not matches:
        return 0.0
    return max(float(match) for match in matches)


def _similarity(left: str, right: str) -> float:
    if not left.strip() or not right.strip():
        return 0.0
    vectorizer = TfidfVectorizer(stop_words="english")
    matrix = vectorizer.fit_transform([left, right])
    return float(cosine_similarity(matrix[0], matrix[1])[0][0] * 100)


def _required_skill_score(candidate_skills: List[str], required_skills: List[str]) -> float:
    if not required_skills:
        return 0.0
    candidate_counter = Counter(skill.lower() for skill in candidate_skills)
    matches = sum(1 for skill in required_skills if candidate_counter[skill.lower()] > 0)
    return (matches / len(required_skills)) * 100
