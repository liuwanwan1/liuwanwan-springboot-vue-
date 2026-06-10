export type UserRole = 'ADMIN' | 'STUDENT' | string;

export interface User {
  id: number | string;
  username: string;
  displayName?: string;
  role: UserRole;
}

export interface LoginPayload {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface DashboardData {
  users?: number;
  students?: number;
  questions?: number;
  exams?: number;
  totalQuestions?: number;
  totalExams?: number;
  publishedExams?: number;
  activeExams?: number;
  attempts?: number;
  submittedAttempts?: number;
  completedAttempts?: number;
  averageScore?: number;
  upcomingExams?: Exam[];
  recentAttempts?: AttemptRecord[];
  [key: string]: unknown;
}

export type QuestionType = 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TRUE_FALSE' | 'SHORT_ANSWER' | string;

export interface QuestionOption {
  id?: number | string;
  label?: string;
  text?: string;
  content?: string;
  value?: string;
}

export interface Question {
  id?: number | string;
  title?: string;
  stem?: string;
  content?: string;
  type?: QuestionType;
  options?: Array<QuestionOption | string>;
  correctAnswers?: string[];
  optionA?: string;
  optionB?: string;
  optionC?: string;
  optionD?: string;
  answer?: string | string[];
  correctAnswer?: string | string[];
  score?: number;
  difficulty?: string;
  analysis?: string;
  createdAt?: string;
  updatedAt?: string;
  [key: string]: unknown;
}

export interface Exam {
  id?: number | string;
  title?: string;
  name?: string;
  description?: string;
  durationMinutes?: number;
  duration?: number;
  totalScore?: number;
  status?: string;
  published?: boolean;
  startTime?: string;
  endTime?: string;
  questionIds?: Array<number | string>;
  questionCount?: number;
  questions?: Array<Question | ExamQuestion>;
  [key: string]: unknown;
}

export interface ExamQuestion {
  id?: number | string;
  questionId?: number | string;
  score?: number;
  sortOrder?: number;
  question?: Question;
}

export interface AttemptStartResponse {
  attemptId?: number | string;
  id?: number | string;
  exam?: Exam;
  questions?: Question[];
  durationMinutes?: number;
  startedAt?: string;
  expiresAt?: string;
  [key: string]: unknown;
}

export interface SubmitAnswer {
  questionId: number | string;
  selectedAnswers: string[];
}

export interface AttemptRecord {
  id?: number | string;
  attemptId?: number | string;
  examId?: number | string;
  examTitle?: string;
  examName?: string;
  score?: number;
  totalScore?: number;
  maxScore?: number;
  status?: string;
  submittedAt?: string;
  startedAt?: string;
  exam?: Exam;
  answers?: AttemptAnswer[];
  durationSeconds?: number;
  [key: string]: unknown;
}

export interface AttemptAnswer {
  id?: number | string;
  questionId?: number | string;
  questionTitle?: string;
  selectedAnswers?: string[];
  correctAnswers?: string[];
  correct?: boolean;
  scoreAwarded?: number;
  maxScore?: number;
}
