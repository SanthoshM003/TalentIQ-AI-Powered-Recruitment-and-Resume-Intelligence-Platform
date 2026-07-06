export type Role = "ADMIN" | "HR" | "CANDIDATE";

export interface AuthResponse {
  token: string;
  id: number;
  name: string;
  email: string;
  role: Role;
}

export interface Job {
  jobId: number;
  title: string;
  description: string;
  requiredSkills: string[];
  createdAt: string;
}

export interface Resume {
  resumeId: number;
  userId: number;
  candidateName: string;
  originalFileName: string;
  skills: string[];
  experience: number;
  score: number;
  uploadedAt: string;
}

export interface Interview {
  interviewId: number;
  resumeId: number;
  candidateName: string;
  jobId: number;
  jobTitle: string;
  scheduledAt: string;
  meetingLink?: string;
  notes?: string;
  status: "SCHEDULED" | "COMPLETED" | "CANCELLED";
}

export interface Analytics {
  totalCandidates: number;
  totalJobs: number;
  scheduledInterviews: number;
  averageScore: number;
  topSkills: Array<{ skill: string; count: number }>;
}
