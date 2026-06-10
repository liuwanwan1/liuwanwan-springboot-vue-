import { http, unwrap } from './http';
import type { AttemptRecord, AttemptStartResponse, SubmitAnswer } from '@/types';

export const studentApi = {
  async listExams(): Promise<unknown> {
    return unwrap(await http.get('/student/exams'));
  },

  async startExam(id: number | string): Promise<AttemptStartResponse> {
    return unwrap<AttemptStartResponse>(await http.post(`/student/exams/${id}/start`));
  },

  async submitAttempt(attemptId: number | string, answers: SubmitAnswer[]): Promise<unknown> {
    return unwrap(await http.post(`/student/attempts/${attemptId}/submit`, { answers }));
  },

  async listAttempts(): Promise<unknown> {
    return unwrap<AttemptRecord[]>(await http.get('/student/attempts'));
  },

  async getAttempt(attemptId: number | string): Promise<AttemptStartResponse> {
    return unwrap<AttemptStartResponse>(await http.get(`/student/attempts/${attemptId}`));
  }
};
