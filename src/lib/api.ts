import type { Analytics, AuthResponse, Interview, Job, Resume, Role } from "../types/api";

const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

async function request<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(options.headers);
  if (!(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${API_URL}${path}`, { ...options, headers });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(error.message ?? "Request failed");
  }
  return response.json();
}

export const api = {
  register: (payload: { name: string; email: string; password: string; role: Role }) =>
    request<AuthResponse>("/api/auth/register", { method: "POST", body: JSON.stringify(payload) }),

  login: (payload: { email: string; password: string }) =>
    request<AuthResponse>("/api/auth/login", { method: "POST", body: JSON.stringify(payload) }),

  jobs: (token: string) => request<Job[]>("/api/jobs", {}, token),

  createJob: (token: string, payload: { title: string; description: string; requiredSkills: string[] }) =>
    request<Job>("/api/jobs", { method: "POST", body: JSON.stringify(payload) }, token),

  ranked: (token: string) => request<Resume[]>("/api/resume/ranked", {}, token),

  uploadResume: (token: string, file: File) => {
    const body = new FormData();
    body.append("file", file);
    return request<Resume>("/api/resume/upload", { method: "POST", body }, token);
  },

  match: (token: string, resumeId: number, jobId: number) =>
    request<Resume>("/api/resume/match", { method: "POST", body: JSON.stringify({ resumeId, jobId }) }, token),

  questions: (token: string, resumeId: number) =>
    request<{ questions: string[] }>(`/api/resume/${resumeId}/questions`, {}, token),

  suggestions: (token: string, resumeId: number, jobId?: number) => {
    const query = jobId ? `?jobId=${jobId}` : "";
    return request<{ suggestions: string[] }>(`/api/resume/${resumeId}/suggestions${query}`, {}, token);
  },

  analytics: (token: string) => request<Analytics>("/api/analytics/dashboard", {}, token),

  interviews: (token: string) => request<Interview[]>("/api/interviews", {}, token),

  scheduleInterview: (
    token: string,
    payload: { resumeId: number; jobId: number; scheduledAt: string; meetingLink?: string; notes?: string }
  ) => request<Interview>("/api/interviews", { method: "POST", body: JSON.stringify(payload) }, token),
};
