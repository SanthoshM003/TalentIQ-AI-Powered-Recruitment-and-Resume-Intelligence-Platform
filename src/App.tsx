import { type ChangeEvent, type FormEvent, useEffect, useMemo, useState } from "react";
import {
  BarChart3,
  Bell,
  Briefcase,
  CalendarClock,
  FileText,
  Lightbulb,
  LogIn,
  Send,
  Upload,
  Users
} from "lucide-react";
import { MetricCard } from "./components/MetricCard";
import { api } from "./lib/api";
import type { Analytics, AuthResponse, Interview, Job, Resume, Role } from "./types/api";

const defaultAnalytics: Analytics = {
  totalCandidates: 0,
  totalJobs: 0,
  scheduledInterviews: 0,
  averageScore: 0,
  topSkills: []
};

export default function App() {
  const [session, setSession] = useState<AuthResponse | null>(() => {
    const saved = localStorage.getItem("ai-recruiter-session");
    return saved ? JSON.parse(saved) : null;
  });
  const [authMode, setAuthMode] = useState<"login" | "register">("register");
  const [name, setName] = useState("Santhosh HR");
  const [email, setEmail] = useState("hr@example.com");
  const [password, setPassword] = useState("password123");
  const [role, setRole] = useState<Role>("HR");
  const [jobs, setJobs] = useState<Job[]>([]);
  const [resumes, setResumes] = useState<Resume[]>([]);
  const [interviews, setInterviews] = useState<Interview[]>([]);
  const [analytics, setAnalytics] = useState<Analytics>(defaultAnalytics);
  const [selectedJobId, setSelectedJobId] = useState<number | undefined>();
  const [selectedResumeId, setSelectedResumeId] = useState<number | undefined>();
  const [questions, setQuestions] = useState<string[]>([]);
  const [suggestions, setSuggestions] = useState<string[]>([]);
  const [message, setMessage] = useState("");

  const token = session?.token;
  const selectedResume = useMemo(
    () => resumes.find((resume) => resume.resumeId === selectedResumeId),
    [resumes, selectedResumeId]
  );

  useEffect(() => {
    if (session) {
      localStorage.setItem("ai-recruiter-session", JSON.stringify(session));
      refreshData(session.token);
    }
  }, [session]);

  async function refreshData(authToken = token) {
    if (!authToken) return;
    const [jobList, rankedList, analyticsData, interviewList] = await Promise.all([
      api.jobs(authToken),
      api.ranked(authToken),
      api.analytics(authToken),
      api.interviews(authToken)
    ]);
    setJobs(jobList);
    setResumes(rankedList);
    setAnalytics(analyticsData);
    setInterviews(interviewList);
    setSelectedJobId((current) => current ?? jobList[0]?.jobId);
    setSelectedResumeId((current) => current ?? rankedList[0]?.resumeId);
  }

  async function handleAuth() {
    try {
      const result =
        authMode === "register"
          ? await api.register({ name, email, password, role })
          : await api.login({ email, password });
      setSession(result);
      setMessage(`Signed in as ${result.name}`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Authentication failed");
    }
  }

  async function handleCreateJob(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!token) return;
    const form = new FormData(event.currentTarget);
    const created = await api.createJob(token, {
      title: String(form.get("title")),
      description: String(form.get("description")),
      requiredSkills: String(form.get("skills"))
        .split(",")
        .map((skill) => skill.trim())
        .filter(Boolean)
    });
    setMessage(`Created job: ${created.title}`);
    event.currentTarget.reset();
    await refreshData();
  }

  async function handleUpload(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!token || !file) return;
    const uploaded = await api.uploadResume(token, file);
    setSelectedResumeId(uploaded.resumeId);
    setMessage(`Uploaded ${uploaded.originalFileName}`);
    await refreshData();
  }

  async function handleMatch(resumeId: number) {
    if (!token || !selectedJobId) return;
    const matched = await api.match(token, resumeId, selectedJobId);
    setMessage(`Match score updated to ${matched.score}%`);
    await refreshData();
  }

  async function handleQuestions() {
    if (!token || !selectedResumeId) return;
    const response = await api.questions(token, selectedResumeId);
    setQuestions(response.questions);
  }

  async function handleSuggestions() {
    if (!token || !selectedResumeId) return;
    const response = await api.suggestions(token, selectedResumeId, selectedJobId);
    setSuggestions(response.suggestions);
  }

  async function handleSchedule(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!token || !selectedResumeId || !selectedJobId) return;
    const form = new FormData(event.currentTarget);
    await api.scheduleInterview(token, {
      resumeId: selectedResumeId,
      jobId: selectedJobId,
      scheduledAt: new Date(String(form.get("scheduledAt"))).toISOString(),
      meetingLink: String(form.get("meetingLink")),
      notes: String(form.get("notes"))
    });
    setMessage("Interview scheduled and email notification queued");
    event.currentTarget.reset();
    await refreshData();
  }

  if (!session) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-paper p-4">
        <section className="w-full max-w-md rounded-md border border-black/10 bg-white p-6 shadow-sm">
          <div className="flex items-center gap-3">
            <div className="grid h-10 w-10 place-items-center rounded-md bg-moss text-white">
              <Users className="h-5 w-5" />
            </div>
            <div>
              <h1 className="text-xl font-semibold text-ink">AI Recruiter Platform</h1>
              <p className="text-sm text-black/60">Secure recruiter access</p>
            </div>
          </div>

          <div className="mt-6 grid grid-cols-2 rounded-md border border-black/10 p-1">
            {(["register", "login"] as const).map((mode) => (
              <button
                key={mode}
                className={`rounded px-3 py-2 text-sm font-medium ${authMode === mode ? "bg-ink text-white" : "text-black/60"}`}
                onClick={() => setAuthMode(mode)}
              >
                {mode === "register" ? "Register" : "Login"}
              </button>
            ))}
          </div>

          <div className="mt-5 space-y-3">
            {authMode === "register" && (
              <input className="w-full rounded-md border border-black/15 px-3 py-2" value={name} onChange={(event) => setName(event.target.value)} placeholder="Name" />
            )}
            <input className="w-full rounded-md border border-black/15 px-3 py-2" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="Email" />
            <input className="w-full rounded-md border border-black/15 px-3 py-2" type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Password" />
            {authMode === "register" && (
              <select className="w-full rounded-md border border-black/15 px-3 py-2" value={role} onChange={(event) => setRole(event.target.value as Role)}>
                <option value="HR">HR</option>
                <option value="ADMIN">ADMIN</option>
                <option value="CANDIDATE">CANDIDATE</option>
              </select>
            )}
            <button className="flex w-full items-center justify-center gap-2 rounded-md bg-moss px-4 py-2 font-semibold text-white" onClick={handleAuth}>
              <LogIn className="h-4 w-4" /> Continue
            </button>
            {message && <p className="text-sm text-coral">{message}</p>}
          </div>
        </section>
      </main>
    );
  }

  return (
    <main className="min-h-screen bg-paper">
      <header className="border-b border-black/10 bg-white">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-5 py-4">
          <div>
            <h1 className="text-2xl font-semibold text-ink">AI Recruiter Platform</h1>
            <p className="text-sm text-black/60">{session.name} · {session.role}</p>
          </div>
          <button
            className="rounded-md border border-black/15 px-3 py-2 text-sm font-medium"
            onClick={() => {
              localStorage.removeItem("ai-recruiter-session");
              setSession(null);
            }}
          >
            Sign out
          </button>
        </div>
      </header>

      <section className="mx-auto max-w-7xl space-y-5 px-5 py-6">
        {message && (
          <div className="flex items-center gap-2 rounded-md border border-moss/25 bg-white px-4 py-3 text-sm text-moss">
            <Bell className="h-4 w-4" /> {message}
          </div>
        )}

        <div className="grid gap-4 md:grid-cols-4">
          <MetricCard label="Candidates" value={analytics.totalCandidates} icon={Users} />
          <MetricCard label="Jobs" value={analytics.totalJobs} icon={Briefcase} />
          <MetricCard label="Scheduled" value={analytics.scheduledInterviews} icon={CalendarClock} />
          <MetricCard label="Avg Score" value={`${analytics.averageScore}%`} icon={BarChart3} />
        </div>

        <div className="grid gap-5 lg:grid-cols-[1.1fr_0.9fr]">
          <section className="rounded-md border border-black/10 bg-white p-4 shadow-sm">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-lg font-semibold">Candidate Ranking</h2>
              <label className="flex cursor-pointer items-center gap-2 rounded-md bg-ink px-3 py-2 text-sm font-semibold text-white">
                <Upload className="h-4 w-4" />
                Upload Resume
                <input className="hidden" type="file" accept=".pdf,.txt" onChange={handleUpload} />
              </label>
            </div>
            <div className="mt-4 overflow-x-auto">
              <table className="w-full min-w-[680px] border-collapse text-sm">
                <thead>
                  <tr className="border-b border-black/10 text-left text-black/60">
                    <th className="py-2">Candidate</th>
                    <th className="py-2">Skills</th>
                    <th className="py-2">Experience</th>
                    <th className="py-2">Score</th>
                    <th className="py-2">Action</th>
                  </tr>
                </thead>
                <tbody>
                  {resumes.map((resume) => (
                    <tr key={resume.resumeId} className="border-b border-black/5">
                      <td className="py-3">
                        <button className="font-semibold text-sky" onClick={() => setSelectedResumeId(resume.resumeId)}>
                          {resume.candidateName}
                        </button>
                        <div className="text-xs text-black/50">{resume.originalFileName}</div>
                      </td>
                      <td className="max-w-xs py-3">{resume.skills.join(", ") || "Pending extraction"}</td>
                      <td className="py-3">{resume.experience} yrs</td>
                      <td className="py-3 font-semibold">{resume.score}%</td>
                      <td className="py-3">
                        <button className="rounded-md bg-moss px-3 py-2 text-xs font-semibold text-white" onClick={() => handleMatch(resume.resumeId)}>
                          Match
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {resumes.length === 0 && <p className="py-8 text-center text-sm text-black/50">No resumes uploaded yet.</p>}
            </div>
          </section>

          <section className="space-y-5">
            <form className="rounded-md border border-black/10 bg-white p-4 shadow-sm" onSubmit={handleCreateJob}>
              <h2 className="flex items-center gap-2 text-lg font-semibold"><Briefcase className="h-5 w-5 text-moss" /> Create Job</h2>
              <div className="mt-4 space-y-3">
                <input name="title" required className="w-full rounded-md border border-black/15 px-3 py-2" placeholder="Java Developer" />
                <textarea name="description" required className="min-h-24 w-full rounded-md border border-black/15 px-3 py-2" placeholder="Looking for Java developer with Spring Boot and SQL" />
                <input name="skills" className="w-full rounded-md border border-black/15 px-3 py-2" placeholder="Java, Spring Boot, SQL" />
                <button className="flex items-center gap-2 rounded-md bg-moss px-4 py-2 font-semibold text-white">
                  <Send className="h-4 w-4" /> Save Job
                </button>
              </div>
            </form>

            <div className="rounded-md border border-black/10 bg-white p-4 shadow-sm">
              <h2 className="text-lg font-semibold">Matching Context</h2>
              <select className="mt-3 w-full rounded-md border border-black/15 px-3 py-2" value={selectedJobId ?? ""} onChange={(event) => setSelectedJobId(Number(event.target.value))}>
                <option value="">Select job</option>
                {jobs.map((job) => <option key={job.jobId} value={job.jobId}>{job.title}</option>)}
              </select>
              <div className="mt-3 flex flex-wrap gap-2">
                {analytics.topSkills.map((item) => (
                  <span key={item.skill} className="rounded-md bg-paper px-2 py-1 text-xs font-medium text-ink">{item.skill} · {item.count}</span>
                ))}
              </div>
            </div>
          </section>
        </div>

        <div className="grid gap-5 lg:grid-cols-3">
          <section className="rounded-md border border-black/10 bg-white p-4 shadow-sm">
            <h2 className="flex items-center gap-2 text-lg font-semibold"><CalendarClock className="h-5 w-5 text-moss" /> Interview Scheduling</h2>
            <form className="mt-4 space-y-3" onSubmit={handleSchedule}>
              <p className="text-sm text-black/60">Selected: {selectedResume?.candidateName ?? "No candidate selected"}</p>
              <input name="scheduledAt" required type="datetime-local" className="w-full rounded-md border border-black/15 px-3 py-2" />
              <input name="meetingLink" className="w-full rounded-md border border-black/15 px-3 py-2" placeholder="Meeting link" />
              <textarea name="notes" className="min-h-20 w-full rounded-md border border-black/15 px-3 py-2" placeholder="Interview notes" />
              <button className="rounded-md bg-coral px-4 py-2 font-semibold text-white">Schedule</button>
            </form>
            <div className="mt-4 space-y-2">
              {interviews.slice(0, 4).map((interview) => (
                <div key={interview.interviewId} className="rounded-md bg-paper p-3 text-sm">
                  <b>{interview.candidateName}</b> for {interview.jobTitle}
                  <div className="text-black/55">{new Date(interview.scheduledAt).toLocaleString()}</div>
                </div>
              ))}
            </div>
          </section>

          <section className="rounded-md border border-black/10 bg-white p-4 shadow-sm">
            <h2 className="flex items-center gap-2 text-lg font-semibold"><FileText className="h-5 w-5 text-moss" /> Interview Questions</h2>
            <button className="mt-4 rounded-md bg-ink px-4 py-2 font-semibold text-white" onClick={handleQuestions}>Generate</button>
            <ul className="mt-4 space-y-3 text-sm">
              {questions.map((question) => <li key={question} className="rounded-md bg-paper p-3">{question}</li>)}
            </ul>
          </section>

          <section className="rounded-md border border-black/10 bg-white p-4 shadow-sm">
            <h2 className="flex items-center gap-2 text-lg font-semibold"><Lightbulb className="h-5 w-5 text-moss" /> Resume Suggestions</h2>
            <button className="mt-4 rounded-md bg-ink px-4 py-2 font-semibold text-white" onClick={handleSuggestions}>Analyze</button>
            <ul className="mt-4 space-y-3 text-sm">
              {suggestions.map((suggestion) => <li key={suggestion} className="rounded-md bg-paper p-3">{suggestion}</li>)}
            </ul>
          </section>
        </div>
      </section>
    </main>
  );
}
